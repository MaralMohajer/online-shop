package org.example.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Turns raw passwords into hashes so that raw passwords are never stored.
 */
public class PasswordHasher {

    private static final String ALGORITHM = "SHA-256";

    /**
     * Hashes a raw password.
     *
     * @param rawPassword the password as typed by the user
     * @return the hexadecimal SHA-256 hash
     * @throws IllegalArgumentException if the password is missing
     */
    public String hash(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password must not be empty.");
        }
        byte[] digest = newDigest().digest(rawPassword.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    private static MessageDigest newDigest() {
        try {
            return MessageDigest.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            // Every Java platform must support SHA-256, so this means a broken runtime.
            throw new IllegalStateException(ALGORITHM + " is not available.", e);
        }
    }
}
