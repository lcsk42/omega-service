package com.lcsk42.biz.authorization.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class OAuth2TokenCustomizerConfig {

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
        return context -> {
            if (!(context.getPrincipal().getPrincipal() instanceof OmegaUserDetails user)) {
                return;
            }
            if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                context.getClaims().claim("uid", user.getUserId());
                context.getClaims().claim("username", user.getUsername());
                if (user.getOrgId() != null) {
                    context.getClaims().claim("orgId", user.getOrgId());
                }
                // 使用可变的 ArrayList，避免 java.util.ImmutableCollections$ListN 被写入
                // oauth2_authorization 的 metadata 后无法通过 Spring Security Jackson 白名单反序列化
                context.getClaims().claim("authorities", user.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .sorted()
                        .collect(Collectors.toCollection(ArrayList::new)));
                return;
            }
            if (OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue())) {
                Set<String> scopes = context.getAuthorizedScopes();
                context.getClaims().claim("preferred_username", user.getUsername());
                if (scopes.contains("profile")) {
                    context.getClaims().claim("name", user.getUsername());
                }
                if (scopes.contains("email") && user.getEmail() != null) {
                    context.getClaims().claim("email", user.getEmail());
                }
            }
        };
    }
}
