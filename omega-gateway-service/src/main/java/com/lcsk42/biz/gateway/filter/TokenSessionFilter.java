package com.lcsk42.biz.gateway.filter;

import com.lcsk42.frameworks.starter.cache.core.Cache;
import com.lcsk42.frameworks.starter.common.util.JwtUtil;
import com.lcsk42.frameworks.starter.core.constant.RedisKeyConstant;
import com.lcsk42.frameworks.starter.gateway.config.GatewayConfiguration;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Optional;

/**
 * 校验 Access Token 是否仍然是当前有效的会话 Token（登录时写入 Redis，登出/重新登录后失效）。
 */
@Component
@RequiredArgsConstructor
public class TokenSessionFilter implements GlobalFilter, Ordered {

    private final Cache cache;

    private final GatewayConfiguration gatewayConfiguration;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isBlank(authorization) || !authorization.startsWith("Bearer")) {
            return chain.filter(exchange);
        }
        return Mono.fromCallable(() -> isSessionActive(authorization))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(active -> {
                    if (active) {
                        return chain.filter(exchange);
                    }
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                });
    }

    private boolean isSessionActive(String authorization) {
        Optional<Long> userIdOptional = JwtUtil.getClaim(authorization,
                gatewayConfiguration.getTokenSecret(),
                "id", Long.class);
        if (userIdOptional.isEmpty()) {
            // 无效或过期的 Token 交给框架的 TokenValidateGlobalFilter 处理
            return true;
        }
        String cachedToken = cache.get(
                RedisKeyConstant.User.getUserAccessToken(userIdOptional.get()));
        if (StringUtils.isBlank(cachedToken)) {
            return false;
        }
        String presentedToken = authorization.replace("Bearer", "").trim();
        return cachedToken.equals(presentedToken);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
