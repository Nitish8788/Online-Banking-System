package com.bank.util;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/** CSRF protection: one random token per session, checked on every POST by CsrfFilter. */
public final class Csrf {
    public static final String ATTR = "csrf";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Csrf() { }

    public static String newToken() {
        byte[] b = new byte[24];
        RANDOM.nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    /** Returns the session's token, creating it on first use. Put it in a hidden field of every form. */
    public static String token(HttpSession session) {
        String t = (String) session.getAttribute(ATTR);
        if (t == null) {
            t = newToken();
            session.setAttribute(ATTR, t);
        }
        return t;
    }

    /** Constant-time comparison. */
    public static boolean matches(String expected, String actual) {
        if (expected == null || actual == null) return false;
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}
