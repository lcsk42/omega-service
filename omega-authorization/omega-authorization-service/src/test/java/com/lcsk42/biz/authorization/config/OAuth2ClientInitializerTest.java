package com.lcsk42.biz.authorization.config;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OAuth2ClientInitializerTest {

    @Test
    void shouldSyncMissingRedirectUrisForExistingPublicClient() {
        RegisteredClient existing = RegisteredClient.withId("client-1")
                .clientId("omega-web")
                .clientName("Omega Web Client")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("http://legacy.local/callback")
                .redirectUri("http://localhost:3000/omega-ui/callback")
                .postLogoutRedirectUri("http://localhost:3000/omega-ui/")
                .scope("openid")
                .build();
        RegisteredClientRepository repository = mock(RegisteredClientRepository.class);
        when(repository.findByClientId("omega-web")).thenReturn(existing);
        OAuth2ClientInitializer initializer = createInitializer(repository);

        initializer.run(null);

        ArgumentCaptor<RegisteredClient> captor =
                ArgumentCaptor.forClass(RegisteredClient.class);
        verify(repository).save(captor.capture());
        RegisteredClient saved = captor.getValue();
        assertEquals("client-1", saved.getId());
        assertEquals("omega-web", saved.getClientId());
        assertTrue(saved.getRedirectUris().contains("http://legacy.local/callback"));
        assertTrue(saved.getRedirectUris().contains("http://localhost/omega-ui/callback"));
        assertTrue(saved.getRedirectUris()
                .contains("http://localhost:3000/omega-ui/callback"));
        assertTrue(saved.getPostLogoutRedirectUris().contains("http://localhost/omega-ui/"));
        assertTrue(saved.getPostLogoutRedirectUris()
                .contains("http://localhost:3000/omega-ui/"));
        assertEquals(3, saved.getRedirectUris().size());
        assertEquals(2, saved.getPostLogoutRedirectUris().size());
    }

    @Test
    void shouldNotSaveWhenExistingClientAlreadyHasConfiguredUris() {
        RegisteredClient existing = RegisteredClient.withId("client-1")
                .clientId("omega-web")
                .clientName("Omega Web Client")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("http://localhost/omega-ui/callback")
                .redirectUri("http://localhost:3000/omega-ui/callback")
                .postLogoutRedirectUri("http://localhost/omega-ui/")
                .postLogoutRedirectUri("http://localhost:3000/omega-ui/")
                .scope("openid")
                .build();
        RegisteredClientRepository repository = mock(RegisteredClientRepository.class);
        when(repository.findByClientId("omega-web")).thenReturn(existing);
        OAuth2ClientInitializer initializer = createInitializer(repository);

        initializer.run(null);

        verify(repository, never()).save(any(RegisteredClient.class));
    }

    private OAuth2ClientInitializer createInitializer(RegisteredClientRepository repository) {
        OAuth2Properties properties = new OAuth2Properties();
        properties.getWebClient().setRedirectUris(List.of(
                "http://localhost/omega-ui/callback",
                "http://localhost:3000/omega-ui/callback"));
        properties.getWebClient().setPostLogoutRedirectUris(List.of(
                "http://localhost/omega-ui/",
                "http://localhost:3000/omega-ui/"));
        return new OAuth2ClientInitializer(repository, mock(PasswordEncoder.class), properties);
    }
}
