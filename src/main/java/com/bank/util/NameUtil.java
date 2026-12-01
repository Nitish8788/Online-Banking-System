package com.bank.util;

/** Hides most letters of a name so we can confirm a receiver without exposing the full name. */
public final class NameUtil {
    private NameUtil() { }

    /** "Nitish Yadav" becomes "Ni**** Ya***". */
    public static String mask(String name) {
        if (name == null || name.isBlank()) return "";
        StringBuilder sb = new StringBuilder();
        for (String w : name.trim().split("\\s+")) {
            if (sb.length() > 0) sb.append(' ');
            int keep = Math.min(2, Math.max(1, w.length() - 1));
            sb.append(w, 0, keep);
            for (int i = keep; i < w.length(); i++) sb.append('*');
        }
        return sb.toString();
    }
}
