package com.lcsk42.biz.admin.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PasswordUtil {

    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String HASH_PREFIX = "pbkdf2_sha256";
    private static final int ITERATIONS = 600_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String password, String salt) {
        if (password == null || salt == null || salt.isBlank()) {
            throw new IllegalArgumentException("Password and salt must not be null or blank");
        }
        byte[] saltBytes = decodeSalt(salt);
        byte[] hashed = pbkdf2(password, saltBytes, ITERATIONS);
        return HASH_PREFIX + "$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(hashed);
    }

    public static boolean verifyPassword(String inputPassword, String storedHash, String salt) {
        if (inputPassword == null || storedHash == null || storedHash.isBlank() || salt == null
                || salt.isBlank()) {
            return false;
        }
        String[] parts = storedHash.split("\\$");
        if (parts.length != 3 || !HASH_PREFIX.equals(parts[0])) {
            return false;
        }
        int iterations;
        try {
            iterations = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            return false;
        }
        if (iterations <= 0 || iterations > 10_000_000) {
            return false;
        }
        byte[] expected;
        try {
            expected = Base64.getDecoder().decode(parts[2]);
        } catch (IllegalArgumentException e) {
            return false;
        }
        byte[] actual = pbkdf2(inputPassword, decodeSalt(salt), iterations);
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            return keyFactory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("密码哈希计算失败", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static byte[] decodeSalt(String salt) {
        try {
            return Base64.getDecoder().decode(salt);
        } catch (IllegalArgumentException e) {
            return salt.getBytes(StandardCharsets.UTF_8);
        }
    }
}
