package com.bank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Loan EMI and Fixed Deposit maths (pure functions, easy to unit test). */
public final class FinanceUtil {
    private FinanceUtil() { }

    /** Monthly EMI = P * r * (1+r)^n / ((1+r)^n - 1), where r is the monthly rate. */
    public static BigDecimal emi(BigDecimal principal, BigDecimal annualRatePercent, int months) {
        if (months <= 0) throw new IllegalArgumentException("months must be positive");
        double p = principal.doubleValue();
        double r = annualRatePercent.doubleValue() / 12 / 100;
        double emi = (r == 0) ? p / months : p * r * Math.pow(1 + r, months) / (Math.pow(1 + r, months) - 1);
        return BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal totalPayable(BigDecimal emi, int months) {
        return emi.multiply(BigDecimal.valueOf(months)).setScale(2, RoundingMode.HALF_UP);
    }

    public static boolean isValidFdTerm(int months) {
        return months == 6 || months == 12 || months == 24 || months == 36;
    }

    /** Yearly interest rate (%) the bank pays for each FD term. */
    public static BigDecimal fdRate(int months) {
        switch (months) {
            case 6:  return new BigDecimal("6.50");
            case 12: return new BigDecimal("7.00");
            case 24: return new BigDecimal("7.25");
            case 36: return new BigDecimal("7.50");
            default: throw new IllegalArgumentException("Unsupported FD term: " + months);
        }
    }

    /** Maturity amount with interest compounded quarterly. */
    public static BigDecimal fdMaturity(BigDecimal principal, BigDecimal annualRatePercent, int months) {
        double r = annualRatePercent.doubleValue() / 400;
        double periods = 4.0 * months / 12.0;
        return BigDecimal.valueOf(principal.doubleValue() * Math.pow(1 + r, periods)).setScale(2, RoundingMode.HALF_UP);
    }

    public static final BigDecimal MAX_LOAN = new BigDecimal("500000");

    /** Yearly loan interest rate (%) by term: short loans are cheaper. */
    public static BigDecimal loanRate(int months) {
        if (months <= 12) return new BigDecimal("10.50");
        if (months <= 36) return new BigDecimal("11.50");
        return new BigDecimal("12.50");
    }
}
