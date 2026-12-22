package com.lcsk42.biz.authorization.security;

import com.lcsk42.biz.admin.client.SystemUserClient;
import com.lcsk42.biz.admin.model.vo.SystemUserAuthVO;
import com.lcsk42.biz.admin.util.PasswordUtil;
import com.lcsk42.frameworks.starter.cache.core.Cache;
import com.lcsk42.frameworks.starter.core.util.CacheUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class OmegaAuthenticationProvider implements AuthenticationProvider {

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(5);

    private final SystemUserClient systemUserClient;

    private final String internalApiSecret;

    private final Cache cache;

    public OmegaAuthenticationProvider(
            SystemUserClient systemUserClient,
            @Value("${FRAMEWORK_INTERNAL_API_SECRET}") String internalApiSecret,
            Cache cache) {
        this.systemUserClient = systemUserClient;
        this.internalApiSecret = internalApiSecret;
        this.cache = cache;
    }

    @Override
    public Authentication authenticate(Authentication authentication)
            throws AuthenticationException {
        String username = StringUtils.trimToEmpty(authentication.getName());
        Object credentials = authentication.getCredentials();
        String rawPassword = credentials == null ? null : credentials.toString();
        if (StringUtils.isBlank(username) || StringUtils.isBlank(rawPassword)) {
            throw new BadCredentialsException("用户名或密码错误");
        }

        String loginFailKey = CacheUtil.buildKey("authorization", "login-fail",
                username.toLowerCase(Locale.ROOT));
        long attempts = cache.incr(loginFailKey);
        if (attempts == 1) {
            cache.expire(loginFailKey, LOGIN_LOCK_DURATION);
        }
        if (attempts > MAX_LOGIN_ATTEMPTS) {
            throw new LockedException("登录尝试过于频繁，请稍后再试");
        }

        SystemUserAuthVO user = systemUserClient.getAuthByUsernameOrEmailOrMobile(
                username, internalApiSecret);
        boolean valid = user != null
                && user.getId() != null
                && !Boolean.TRUE.equals(user.getDisabled())
                && !Boolean.TRUE.equals(user.getDeleted())
                && StringUtils.isNoneBlank(user.getPassword(), user.getSalt())
                && PasswordUtil.verifyPassword(rawPassword, user.getPassword(), user.getSalt());
        if (!valid) {
            throw new BadCredentialsException("用户名或密码错误");
        }
        cache.delete(loginFailKey);

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (user.getRoleCodes() != null) {
            user.getRoleCodes().stream()
                    .filter(StringUtils::isNotBlank)
                    .map(roleCode -> "ROLE_" + roleCode)
                    .distinct()
                    .sorted()
                    .forEach(role -> authorities.add(new SimpleGrantedAuthority(role)));
        }
        if (user.getPermissionCodes() != null) {
            user.getPermissionCodes().stream()
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .sorted()
                    .forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));
        }
        if (authorities.isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        OmegaUserDetails userDetails = new OmegaUserDetails(
                user.getId(),
                user.getOrgId(),
                user.getUsername(),
                user.getEmail(),
                user.getMobile(),
                Boolean.TRUE.equals(user.getInternal()),
                Boolean.TRUE.equals(user.getDisabled()),
                user.getPassword(),
                authorities);
        return UsernamePasswordAuthenticationToken.authenticated(
                userDetails, null, authorities);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
