package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class PasswordUtilTest {
    @Test void hashIsBcryptAndDifferentEachTime() {
        String h1 = PasswordUtil.hash("secret1"), h2 = PasswordUtil.hash("secret1");
        assertTrue(PasswordUtil.isBcrypt(h1));
        assertNotEquals(h1, h2);
        assertEquals(60, h1.length());
    }
    @Test void verifyAcceptsCorrectAndRejectsWrongPassword() {
        String h = PasswordUtil.hash("secret1");
        assertTrue(PasswordUtil.verify("secret1", h));
        assertFalse(PasswordUtil.verify("secret2", h));
    }
    @Test void verifyHandlesNullAndBadHash() {
        assertFalse(PasswordUtil.verify(null, "x"));
        assertFalse(PasswordUtil.verify("abc", null));
        assertFalse(PasswordUtil.verify("abc", "$2a$broken"));
    }
    @Test void legacySha256HashStillVerifies() {
        String legacy = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"; // sha256("abc")
        assertEquals(legacy, PasswordUtil.legacySha256("abc"));
        assertTrue(PasswordUtil.verify("abc", legacy));
        assertFalse(PasswordUtil.isBcrypt(legacy));
    }
    @Test void escapeBlocksHtml() {
        assertEquals("&lt;script&gt;", PasswordUtil.esc("<script>"));
        assertEquals("&quot;hi&quot;", PasswordUtil.esc("\"hi\""));
        assertEquals("", PasswordUtil.esc(null));
    }
}
