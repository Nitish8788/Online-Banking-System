package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class CsrfTest {
    @Test void tokensAreLongAndDifferent() {
        String a = Csrf.newToken(), b = Csrf.newToken();
        assertEquals(48, a.length());
        assertNotEquals(a, b);
    }
    @Test void matchesOnlyTheSameToken() {
        String t = Csrf.newToken();
        assertTrue(Csrf.matches(t, t));
        assertFalse(Csrf.matches(t, Csrf.newToken()));
    }
    @Test void missingTokenNeverMatches() {
        assertFalse(Csrf.matches(null, "abc"));
        assertFalse(Csrf.matches("abc", null));
        assertFalse(Csrf.matches(null, null));
    }
}
