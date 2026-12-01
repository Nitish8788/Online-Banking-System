package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FinanceUtilTest {
    @Test void emiMatchesKnownValue() {
        // Rs 1,00,000 at 12% per year for 12 months -> EMI 8884.88
        assertEquals(new BigDecimal("8884.88"),
                FinanceUtil.emi(new BigDecimal("100000"), new BigDecimal("12"), 12));
    }
    @Test void emiWithZeroInterestIsPlainDivision() {
        assertEquals(new BigDecimal("1000.00"),
                FinanceUtil.emi(new BigDecimal("12000"), BigDecimal.ZERO, 12));
    }
    @Test void emiRejectsZeroMonths() {
        assertThrows(IllegalArgumentException.class,
                () -> FinanceUtil.emi(new BigDecimal("1000"), new BigDecimal("10"), 0));
    }
    @Test void totalPayableIsEmiTimesMonths() {
        assertEquals(new BigDecimal("12000.00"), FinanceUtil.totalPayable(new BigDecimal("1000.00"), 12));
    }
    @Test void fdTermsAndRates() {
        assertTrue(FinanceUtil.isValidFdTerm(12));
        assertFalse(FinanceUtil.isValidFdTerm(7));
        assertEquals(0, new BigDecimal("7.00").compareTo(FinanceUtil.fdRate(12)));
        assertEquals(0, new BigDecimal("7.50").compareTo(FinanceUtil.fdRate(36)));
        assertThrows(IllegalArgumentException.class, () -> FinanceUtil.fdRate(5));
    }
    @Test void fdMaturityCompoundsQuarterly() {
        // 10000 at 8% for 1 year, quarterly: 10000 * 1.02^4 = 10824.32
        assertEquals(new BigDecimal("10824.32"),
                FinanceUtil.fdMaturity(new BigDecimal("10000"), new BigDecimal("8"), 12));
    }
    @Test void fdMaturityIsMoreThanPrincipal() {
        BigDecimal p = new BigDecimal("5000");
        assertTrue(FinanceUtil.fdMaturity(p, FinanceUtil.fdRate(6), 6).compareTo(p) > 0);
    }
    @Test void loanRateDependsOnTerm() {
        assertEquals(0, new BigDecimal("10.50").compareTo(FinanceUtil.loanRate(12)));
        assertEquals(0, new BigDecimal("11.50").compareTo(FinanceUtil.loanRate(24)));
        assertEquals(0, new BigDecimal("12.50").compareTo(FinanceUtil.loanRate(60)));
    }
    @Test void maxLoanIsFiveLakh() {
        assertEquals(0, new BigDecimal("500000").compareTo(FinanceUtil.MAX_LOAN));
    }
}
