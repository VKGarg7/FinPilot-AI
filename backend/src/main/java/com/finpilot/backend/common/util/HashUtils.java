package com.finpilot.backend.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Shared hashing helpers used across modules (e.g. step-up challenge secrets).
 * Centralizes the SHA-256 + hex encoding logic so providers don't each reimplement it.
 */
public final class HashUtils {

    private HashUtils() {
    }

    /** SHA-256 hash of the given value, hex-encoded. */
    public static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}