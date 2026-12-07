package com.example.depot.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.Base64;

public final class PasswordHasher {
    private static final int ITERATIONS = 210_000, KEY_BITS = 256;

    private PasswordHasher() {}

    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] h = pbkdf2(password.toCharArray(), salt, ITERATIONS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(h);
    }

    public static boolean verify(String password, String stored) {
        String[] p = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(p[1]);
        byte[] expected = Base64.getDecoder().decode(p[2]);
        byte[] actual = pbkdf2(password.toCharArray(), salt, Integer.parseInt(p[0]));
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] pbkdf2(char[] pw, byte[] salt, int iter) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(pw, salt, iter, KEY_BITS)).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}