package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import com.bank.model.BankException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValidatorTest {
    @Test void validEmails() {
        assertTrue(Validator.isValidEmail("nitish@test.com"));
        assertTrue(Validator.isValidEmail("a.b+c@mail.co.in"));
    }
    @Test void invalidEmails() {
        assertFalse(Validator.isValidEmail(null));
        assertFalse(Validator.isValidEmail("plainaddress"));
        assertFalse(Validator.isValidEmail("a@b"));
    }
    @Test void passwordNeedsSixChars() {
        assertTrue(Validator.isValidPassword("123456"));
        assertFalse(Validator.isValidPassword("12345"));
        assertFalse(Validator.isValidPassword(null));
    }
    @Test void nameRules() {
        assertTrue(Validator.isValidName("Nitish Yadav"));
        assertFalse(Validator.isValidName("   "));
        assertFalse(Validator.isValidName(null));
    }
    @Test void dateRules() {
        assertTrue(Validator.isValidDate("2026-11-30"));
        assertFalse(Validator.isValidDate("30-11-2026"));
        assertFalse(Validator.isValidDate("2026-13-45"));
        assertFalse(Validator.isValidDate(""));
        assertFalse(Validator.isValidDate(null));
    }
    @Test void parseAmountRoundsToTwoDecimals() throws BankException {
        assertEquals(new BigDecimal("10.46"), Validator.parseAmount("10.456"));
        assertEquals(new BigDecimal("500.00"), Validator.parseAmount(" 500 "));
    }
    @Test void parseAmountRejectsBadInput() {
        assertThrows(BankException.class, () -> Validator.parseAmount(null));
        assertThrows(BankException.class, () -> Validator.parseAmount(""));
        assertThrows(BankException.class, () -> Validator.parseAmount("abc"));
        assertThrows(BankException.class, () -> Validator.parseAmount("0"));
        assertThrows(BankException.class, () -> Validator.parseAmount("-50"));
        assertThrows(BankException.class, () -> Validator.parseAmount("99999999"));
    }
    @Test void parseIntWorksAndRejectsText() throws BankException {
        assertEquals(12, Validator.parseInt(" 12 ", "term"));
        assertThrows(BankException.class, () -> Validator.parseInt("x", "term"));
        assertThrows(BankException.class, () -> Validator.parseInt(null, "term"));
    }
}
