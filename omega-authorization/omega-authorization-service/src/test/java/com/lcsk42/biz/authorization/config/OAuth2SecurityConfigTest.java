package com.lcsk42.biz.authorization.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class OAuth2SecurityConfigTest {

    @Test
    void shouldDeserializeCustomTokenClaimsMetadata() throws Exception {
        ObjectMapper objectMapper = OAuth2SecurityConfig.createAuthorizationObjectMapper();

        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", 1L);
        claims.put("orgId", 2L);
        claims.put("authorities", new ArrayList<>(List.of("admin:user:list")));
        claims.put("scope", Collections.unmodifiableSet(
                new LinkedHashSet<>(List.of("openid", "read"))));
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("metadata.token.claims",
                Collections.unmodifiableMap(new HashMap<>(claims)));
        metadata.put("metadata.token.invalidated", false);

        String json = objectMapper.writeValueAsString(Collections.unmodifiableMap(metadata));
        Map<String, Object> restored = objectMapper.readValue(json,
                new TypeReference<Map<String, Object>>() {
                });

        @SuppressWarnings("unchecked")
        Map<String, Object> restoredClaims =
                (Map<String, Object>) restored.get("metadata.token.claims");
        assertThat(restoredClaims).containsKeys("uid", "orgId", "authorities", "scope");
        assertThat(((Number) restoredClaims.get("uid")).longValue()).isEqualTo(1L);
        assertThat(((Number) restoredClaims.get("orgId")).longValue()).isEqualTo(2L);
        assertThat(restoredClaims.get("authorities"))
                .isEqualTo(new ArrayList<>(List.of("admin:user:list")));
        assertThat(restored.get("metadata.token.invalidated")).isEqualTo(false);
    }
}
