package com.lcsk42.biz.authorization.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.jackson2.SecurityJackson2Modules;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.jackson2.OAuth2AuthorizationServerJackson2Module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OmegaUserDetailsJsonTest {

    @Test
    void shouldDeserializeAsOAuth2AuthorizationAttribute() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        ClassLoader classLoader = JdbcOAuth2AuthorizationService.class.getClassLoader();
        objectMapper.registerModules(SecurityJackson2Modules.getModules(classLoader));
        objectMapper.registerModule(new OAuth2AuthorizationServerJackson2Module());

        OmegaUserDetails userDetails = new OmegaUserDetails(
                1L, 2L, "admin", "admin@example.com", "13800000000",
                true, false, "{noop}secret",
                new ArrayList<>(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(userDetails, null,
                        userDetails.getAuthorities());

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("java.security.Principal", authentication);
        String json = objectMapper.writeValueAsString(Collections.unmodifiableMap(attributes));

        assertFalse(json.contains("{noop}secret"));

        Map<String, Object> restoredAttributes = objectMapper.readValue(json,
                new TypeReference<Map<String, Object>>() {
                });
        Object restoredAuthentication = restoredAttributes.get("java.security.Principal");
        assertInstanceOf(UsernamePasswordAuthenticationToken.class, restoredAuthentication);

        Object principal = ((UsernamePasswordAuthenticationToken) restoredAuthentication)
                .getPrincipal();
        assertInstanceOf(OmegaUserDetails.class, principal);
        OmegaUserDetails restored = (OmegaUserDetails) principal;
        assertEquals(1L, restored.getUserId());
        assertEquals(2L, restored.getOrgId());
        assertEquals("admin", restored.getUsername());
        assertEquals("admin@example.com", restored.getEmail());
        assertEquals("13800000000", restored.getMobile());
        assertTrue(restored.isInternal());
        assertFalse(restored.isDisabled());
        assertTrue(restored.isEnabled());
        assertEquals(1, restored.getAuthorities().size());
        assertEquals("ROLE_ADMIN",
                restored.getAuthorities().iterator().next().getAuthority());
        assertNull(restored.getPassword());
        assertEquals(userDetails, restored);
        assertEquals(userDetails.hashCode(), restored.hashCode());
        assertNotEquals(userDetails,
                new OmegaUserDetails(99L, 2L, "other", null, null, false, false, null,
                        List.of()));

        SessionRegistryImpl sessionRegistry = new SessionRegistryImpl();
        sessionRegistry.registerNewSession("session-1", userDetails);
        assertEquals(1, sessionRegistry.getAllSessions(restored, false).size());
    }
}
