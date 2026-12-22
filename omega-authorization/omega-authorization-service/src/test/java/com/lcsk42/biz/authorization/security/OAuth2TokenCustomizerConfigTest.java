package com.lcsk42.biz.authorization.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.jackson2.SecurityJackson2Modules;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.jackson2.OAuth2AuthorizationServerJackson2Module;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OAuth2TokenCustomizerConfigTest {

    @Test
    void authoritiesClaimShouldBeSerializableAuthorizationMetadata() throws Exception {
        OmegaUserDetails userDetails = new OmegaUserDetails(
                1L, 2L, "admin", "admin@example.com", null, true, false, null,
                new ArrayList<>(List.of(
                        new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"),
                        new SimpleGrantedAuthority("admin:user:list"))));
        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(userDetails, null,
                        userDetails.getAuthorities());
        RegisteredClient registeredClient = RegisteredClient.withId("client-pk")
                .clientId("omega-web")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("http://localhost:3000/callback")
                .build();

        JwtEncodingContext context = JwtEncodingContext.with(
                        JwsHeader.with(SignatureAlgorithm.RS256), JwtClaimsSet.builder())
                .registeredClient(registeredClient)
                .principal(authentication)
                .authorizedScopes(Set.of("openid", "read"))
                .tokenType(OAuth2TokenType.ACCESS_TOKEN)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .build();

        new OAuth2TokenCustomizerConfig().jwtTokenCustomizer().customize(context);

        Object authorities = context.getClaims().build().getClaims().get("authorities");
        assertThat(authorities).isInstanceOf(ArrayList.class);
        assertThat(authorities)
                .isEqualTo(new ArrayList<>(List.of("ROLE_SUPER_ADMIN", "admin:user:list")));

        ObjectMapper objectMapper = new ObjectMapper();
        ClassLoader classLoader = JdbcOAuth2AuthorizationService.class.getClassLoader();
        objectMapper.registerModules(SecurityJackson2Modules.getModules(classLoader));
        objectMapper.registerModule(new OAuth2AuthorizationServerJackson2Module());

        Map<String, Object> claims = new HashMap<>();
        claims.put("authorities", authorities);
        claims.put("scope", Collections.unmodifiableSet(
                new LinkedHashSet<>(List.of("openid", "read"))));
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("metadata.token.claims", claims);
        metadata.put("metadata.token.invalidated", false);

        String json = objectMapper.writeValueAsString(Collections.unmodifiableMap(metadata));
        Map<String, Object> restored = objectMapper.readValue(json,
                new TypeReference<Map<String, Object>>() {
                });

        assertThat(restored).containsKeys("metadata.token.claims", "metadata.token.invalidated");
    }
}
