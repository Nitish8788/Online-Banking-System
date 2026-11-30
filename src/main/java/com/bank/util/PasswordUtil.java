package com.bank.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.mindrot.jbcrypt.BCrypt;

/** Password hashing (BCrypt with salt) and HTML escaping helpers. */
public final class PasswordUtil {
    private PasswordUtil() { }

    /** Hashes a password with BCrypt. Every call gives a different hash (random salt). */
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    /** Checks a password against a stored hash. Also accepts old SHA-256 hashes (legacy users). */
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) return false;
        if (isBcrypt(stored)) {
            try {
                return BCrypt.checkpw(password, stored);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return legacySha256(password).equals(stored);
    }

    /** True if the stored hash is in BCrypt format. */
    public static boolean isBcrypt(String stored) {
        return stored != null && stored.startsWith("$2");
    }

    /** Old hashing method, kept only so existing accounts can still log in (then get upgraded). */
    public static String legacySha256(String password) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Escapes HTML to prevent XSS when printing user data in JSP. */
    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
