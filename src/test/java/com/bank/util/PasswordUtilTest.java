package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class PasswordUtilTest {
    @Test void hashIsDeterministicAnd64Chars() {
        assertEquals(PasswordUtil.hash("abc"), PasswordUtil.hash("abc"));
        assertEquals(64, PasswordUtil.hash("abc").length());
    }
    @Test void differentPasswordsGiveDifferentHashes() {
        assertNotEquals(PasswordUtil.hash("abc"), PasswordUtil.hash("abd"));
    }
    @Test void escapeBlocksHtml() {
        assertEquals("&lt;script&gt;", PasswordUtil.esc("<script>"));
        assertEquals("", PasswordUtil.esc(null));
    }
}
