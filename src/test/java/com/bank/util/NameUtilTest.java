package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class NameUtilTest {
    @Test void masksEachWord() {
        assertEquals("Ni**** Ya***", NameUtil.mask("Nitish Yadav"));
    }
    @Test void shortWordsKeepOneLetter() {
        assertEquals("A*", NameUtil.mask("Al"));
        assertEquals("A", NameUtil.mask("A"));
    }
    @Test void handlesEmptyAndExtraSpaces() {
        assertEquals("", NameUtil.mask(null));
        assertEquals("", NameUtil.mask("   "));
        assertEquals("Ra** Si***", NameUtil.mask("  Ravi   Singh "));
    }
}
