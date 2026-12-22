package com.lcsk42.biz.admin.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordUtilTest {

    @Test
    void hashAndVerifyPassword() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword("P@ssw0rd!", salt);

        assertThat(hash).startsWith("pbkdf2_sha256$");
        assertThat(hash).doesNotContain("P@ssw0rd!");
        assertThat(PasswordUtil.verifyPassword("P@ssw0rd!", hash, salt)).isTrue();
        assertThat(PasswordUtil.verifyPassword("wrong-password", hash, salt)).isFalse();
    }

    @Test
    void differentSaltsProduceDifferentHashes() {
        String firstHash = PasswordUtil.hashPassword("P@ssw0rd!", PasswordUtil.generateSalt());
        String secondHash = PasswordUtil.hashPassword("P@ssw0rd!", PasswordUtil.generateSalt());

        assertThat(firstHash).isNotEqualTo(secondHash);
    }

    @Test
    void verifyRejectsInvalidInputs() {
        assertThat(PasswordUtil.verifyPassword(null, null, null)).isFalse();
        assertThat(PasswordUtil.verifyPassword("", "", "")).isFalse();
        assertThat(PasswordUtil.verifyPassword("P@ssw0rd!", "legacy-sha256-hash", "salt"))
                .isFalse();
    }
}
