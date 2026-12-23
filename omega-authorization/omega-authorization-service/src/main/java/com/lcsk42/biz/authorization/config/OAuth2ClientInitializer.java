package com.lcsk42.biz.authorization.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2ClientInitializer implements ApplicationRunner {

    private final RegisteredClientRepository registeredClientRepository;

    private final PasswordEncoder passwordEncoder;

    private final OAuth2Properties oauth2Properties;

    @Override
    public void run(ApplicationArguments args) {
        seedPublicWebClient();
        seedServiceClient();
    }

    private void seedPublicWebClient() {
        OAuth2Properties.WebClient webClient = oauth2Properties.getWebClient();
        if (StringUtils.isBlank(webClient.getClientId())) {
            return;
        }
        List<String> redirectUris = webClient.getRedirectUris().stream()
                .filter(StringUtils::isNotBlank)
                .toList();
        List<String> postLogoutRedirectUris = webClient.getPostLogoutRedirectUris().stream()
                .filter(StringUtils::isNotBlank)
                .toList();
        RegisteredClient existing = registeredClientRepository
                .findByClientId(webClient.getClientId());
        if (existing != null) {
            syncPublicWebClient(existing, redirectUris, postLogoutRedirectUris);
            return;
        }
        RegisteredClient.Builder builder = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(webClient.getClientId())
                .clientName("Omega Web Client")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .scopes(scopes -> scopes.addAll(webClient.getScopes()))
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(webClient.isRequireAuthorizationConsent())
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                        .accessTokenTimeToLive(webClient.getAccessTokenTtl())
                        .refreshTokenTimeToLive(webClient.getRefreshTokenTtl())
                        .authorizationCodeTimeToLive(webClient.getAuthorizationCodeTtl())
                        .reuseRefreshTokens(false)
                        .idTokenSignatureAlgorithm(SignatureAlgorithm.RS256)
                        .build());
        if (!redirectUris.isEmpty()) {
            builder.redirectUris(uris -> uris.addAll(redirectUris));
        }
        if (!postLogoutRedirectUris.isEmpty()) {
            builder.postLogoutRedirectUris(uris -> uris.addAll(postLogoutRedirectUris));
        }
        saveIgnoreDuplicate(builder.build(), webClient.getClientId());
        log.info("已初始化 OAuth2 公共客户端: {}", webClient.getClientId());
    }

    private void syncPublicWebClient(RegisteredClient existing, List<String> redirectUris,
            List<String> postLogoutRedirectUris) {
        Set<String> missingRedirectUris = new LinkedHashSet<>(redirectUris);
        missingRedirectUris.removeAll(existing.getRedirectUris());
        Set<String> missingPostLogoutRedirectUris =
                new LinkedHashSet<>(postLogoutRedirectUris);
        missingPostLogoutRedirectUris.removeAll(existing.getPostLogoutRedirectUris());
        if (missingRedirectUris.isEmpty() && missingPostLogoutRedirectUris.isEmpty()) {
            return;
        }
        RegisteredClient updated = RegisteredClient.from(existing)
                .redirectUris(uris -> uris.addAll(missingRedirectUris))
                .postLogoutRedirectUris(uris -> uris.addAll(missingPostLogoutRedirectUris))
                .build();
        registeredClientRepository.save(updated);
        log.info("已同步 OAuth2 公共客户端 {} 的回调地址: redirectUris={}, postLogoutRedirectUris={}",
                existing.getClientId(), missingRedirectUris, missingPostLogoutRedirectUris);
    }

    private void seedServiceClient() {
        OAuth2Properties.ServiceClient serviceClient = oauth2Properties.getServiceClient();
        if (StringUtils.isBlank(serviceClient.getClientId())) {
            return;
        }
        if (registeredClientRepository.findByClientId(serviceClient.getClientId()) != null) {
            return;
        }
        if (StringUtils.isBlank(serviceClient.getClientSecret())) {
            log.warn("未配置 OAUTH2_SERVICE_CLIENT_SECRET，跳过初始化服务间调用客户端: {}",
                    serviceClient.getClientId());
            return;
        }
        RegisteredClient client = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(serviceClient.getClientId())
                .clientSecret(passwordEncoder.encode(serviceClient.getClientSecret()))
                .clientName("Omega Service Client")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scopes(scopes -> scopes.addAll(serviceClient.getScopes()))
                .tokenSettings(TokenSettings.builder()
                        .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                        .accessTokenTimeToLive(serviceClient.getAccessTokenTtl())
                        .build())
                .build();
        saveIgnoreDuplicate(client, serviceClient.getClientId());
        log.info("已初始化 OAuth2 服务客户端: {}", serviceClient.getClientId());
    }

    private void saveIgnoreDuplicate(RegisteredClient client, String clientId) {
        try {
            registeredClientRepository.save(client);
        } catch (DataIntegrityViolationException e) {
            log.debug("OAuth2 客户端 {} 已由其他实例初始化", clientId);
        }
    }
}
