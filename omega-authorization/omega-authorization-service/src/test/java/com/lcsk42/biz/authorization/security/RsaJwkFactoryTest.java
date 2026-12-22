package com.lcsk42.biz.authorization.security;

import com.nimbusds.jose.jwk.RSAKey;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RsaJwkFactoryTest {

    @Test
    void generatesEphemeralKeyWhenPrivateKeyBlank() {
        RSAKey rsaKey = RsaJwkFactory.create("test-kid", "");

        assertThat(rsaKey.getKeyID()).isEqualTo("test-kid");
        assertThat(rsaKey.isPrivate()).isTrue();
        assertThat(rsaKey.getAlgorithm().getName()).isEqualTo("RS256");
    }

    @Test
    void parsesPkcs8PrivateKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder().encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";

        RSAKey rsaKey = RsaJwkFactory.create("pem-kid", pem);

        assertThat(rsaKey.getKeyID()).isEqualTo("pem-kid");
        assertThat(rsaKey.isPrivate()).isTrue();
        assertThat(rsaKey.toRSAPublicKey().getModulus())
                .isEqualTo(((java.security.interfaces.RSAPublicKey) keyPair.getPublic())
                        .getModulus());
    }

    @Test
    void rejectsInvalidPrivateKey() {
        assertThatThrownBy(() -> RsaJwkFactory.create("bad-kid", "not-a-key"))
                .isInstanceOf(IllegalStateException.class);
    }
}
