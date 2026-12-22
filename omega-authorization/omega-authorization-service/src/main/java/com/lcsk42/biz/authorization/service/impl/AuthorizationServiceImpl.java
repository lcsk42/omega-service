package com.lcsk42.biz.authorization.service.impl;

import com.lcsk42.biz.admin.client.SystemUserClient;
import com.lcsk42.biz.admin.model.vo.SystemUserAuthVO;
import com.lcsk42.biz.admin.model.vo.SystemUserVO;
import com.lcsk42.biz.authorization.common.exception.AuthorizationErrorCode;
import com.lcsk42.biz.authorization.model.dto.UserLoginDTO;
import com.lcsk42.biz.authorization.model.vo.TokenVO;
import com.lcsk42.biz.authorization.service.AuthorizationService;
import com.lcsk42.biz.admin.util.PasswordUtil;
import com.lcsk42.frameworks.starter.cache.core.Cache;
import com.lcsk42.frameworks.starter.common.util.JwtUtil;
import com.lcsk42.frameworks.starter.common.util.UserContext;
import com.lcsk42.frameworks.starter.convention.model.BaseUserInfoDTO;
import com.lcsk42.frameworks.starter.core.constant.RedisKeyConstant;
import com.lcsk42.frameworks.starter.core.util.CacheUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class AuthorizationServiceImpl implements AuthorizationService {

    private static final long TEN_MINUTE = 10 * 60L;
    private static final long SEVEN_DAY = 7 * 24 * 60 * 60L;
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(5);

    private final String secret;

    private final String internalApiSecret;

    private final SystemUserClient systemUserClient;

    private final Cache cache;

    public AuthorizationServiceImpl(
            @Value("${FRAMEWORK_GATEWAY_TOKEN_SECRET}") String secret,
            @Value("${FRAMEWORK_INTERNAL_API_SECRET:${FRAMEWORK_GATEWAY_TOKEN_SECRET}}") String internalApiSecret,
            SystemUserClient systemUserClient,
            Cache cache) {
        this.secret = secret;
        this.internalApiSecret = internalApiSecret;
        this.systemUserClient = systemUserClient;
        this.cache = cache;
    }

    @Override
    public TokenVO createToken(UserLoginDTO userLoginDTO) {
        String usernameOrEmailOrMobile = StringUtils.trimToEmpty(
                userLoginDTO.getUsernameOrEmailOrMobile());
        String password = userLoginDTO.getPassword();

        String loginFailKey = CacheUtil.buildKey("authorization", "login-fail",
                StringUtils.lowerCase(usernameOrEmailOrMobile));
        long attempts = cache.incr(loginFailKey);
        if (attempts == 1) {
            cache.expire(loginFailKey, LOGIN_LOCK_DURATION);
        }
        if (attempts > MAX_LOGIN_ATTEMPTS) {
            throw AuthorizationErrorCode.LOGIN_LOCKED.toException();
        }

        SystemUserAuthVO user = systemUserClient.getAuthByUsernameOrEmailOrMobile(
                usernameOrEmailOrMobile, internalApiSecret);

        boolean loginValid = user != null
                && user.getId() != null
                && !Boolean.TRUE.equals(user.getDisabled())
                && !Boolean.TRUE.equals(user.getDeleted())
                && StringUtils.isNoneBlank(user.getPassword(), user.getSalt())
                && PasswordUtil.verifyPassword(password, user.getPassword(), user.getSalt());
        if (!loginValid) {
            throw AuthorizationErrorCode.LOGIN_FAILED.toException();
        }
        cache.delete(loginFailKey);

        Long id = user.getId();
        Map<String, Object> claims = new HashMap<>();
        claims.put(SystemUserAuthVO.Fields.id, id);
        if (user.getOrgId() != null) {
            claims.put(SystemUserAuthVO.Fields.orgId, user.getOrgId());
        }
        claims.put(SystemUserAuthVO.Fields.username, user.getUsername());
        if (user.getEmail() != null) {
            claims.put(SystemUserAuthVO.Fields.email, user.getEmail());
        }
        if (user.getMobile() != null) {
            claims.put(SystemUserAuthVO.Fields.mobile, user.getMobile());
        }
        if (user.getInternal() != null) {
            claims.put(SystemUserAuthVO.Fields.internal, user.getInternal());
        }

        String accessToken = JwtUtil.generateToken(claims, secret, TEN_MINUTE);
        String refreshToken = JwtUtil.generateToken(claims, secret, SEVEN_DAY);

        // 存储 id 和 Token 的对应关系
        cache.put(RedisKeyConstant.User.getUserAccessToken(id), accessToken,
                Duration.ofSeconds(TEN_MINUTE));
        cache.put(RedisKeyConstant.User.getUserRefreshToken(id), refreshToken,
                Duration.ofSeconds(SEVEN_DAY));

        return new TokenVO()
                .setAccessToken(accessToken)
                .setRefreshToken(refreshToken);
    }

    @Override
    public Boolean logout() {
        String token = Optional.ofNullable(UserContext.getUser())
                .map(BaseUserInfoDTO::getToken)
                .orElseThrow(AuthorizationErrorCode.LOGOUT_FAILED::toException);
        Long id = JwtUtil.getClaim(token, secret, SystemUserAuthVO.Fields.id, Long.class)
                .orElseThrow(AuthorizationErrorCode.LOGOUT_FAILED::toException);

        // 根据当前的 UserId 查询现有的 Token
        String accessToken = cache.get(RedisKeyConstant.User.getUserAccessToken(id));
        String refreshToken = cache.get(RedisKeyConstant.User.getUserRefreshToken(id));
        // 删除查询到对应的 Token 数据
        cache.delete(
                RedisKeyConstant.User.getUserAccessToken(id),
                RedisKeyConstant.User.getUserRefreshToken(id));
        // 增加 Token 黑名单
        Stream.of(accessToken, refreshToken)
                .filter(StringUtils::isNoneBlank)
                .map(RedisKeyConstant.User::getUserBlockToken)
                // 这里的 put 使用 refresh token 的时间，肯定没问题
                .forEach(userBlockToken -> cache.put(userBlockToken, 0,
                        Duration.ofSeconds(SEVEN_DAY)));

        return Boolean.TRUE;
    }

    @Override
    public String refreshToken() {
        String token = Optional.ofNullable(UserContext.getUser())
                .map(BaseUserInfoDTO::getToken)
                .orElse(StringUtils.EMPTY);
        Optional<Long> idOptional = JwtUtil.getClaim(token, secret,
                SystemUserAuthVO.Fields.id, Long.class);
        if (idOptional.isEmpty()) {
            return StringUtils.EMPTY;
        }
        Long id = idOptional.get();
        String refreshToken = cache.get(RedisKeyConstant.User.getUserRefreshToken(id));
        if (StringUtils.isBlank(refreshToken)) {
            return StringUtils.EMPTY;
        }
        SystemUserVO user = systemUserClient.get(id);
        if (user == null || Boolean.TRUE.equals(user.getDisabled())) {
            return StringUtils.EMPTY;
        }

        String accessToken = JwtUtil.refreshToken(token, secret, TEN_MINUTE)
                .orElse(StringUtils.EMPTY);
        if (StringUtils.isNotBlank(accessToken)) {
            JwtUtil.getClaim(accessToken, secret, SystemUserAuthVO.Fields.id, Long.class)
                    // 存储 id 和 token 的对应关系
                    .ifPresent(userId -> cache.put(
                            RedisKeyConstant.User.getUserAccessToken(userId),
                            accessToken,
                            Duration.ofSeconds(TEN_MINUTE)));
        }
        return accessToken;
    }
}
