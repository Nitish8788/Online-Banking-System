package com.bank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Small helpers for the dashboard charts. */
public final class ChartUtil {
    private ChartUtil() { }

    /** value as a 0..100 percentage of max (0 when max is zero). */
    public static int percent(BigDecimal value, BigDecimal max) {
        if (value == null || max == null || max.signum() <= 0) return 0;
        int p = value.multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue();
        return Math.max(0, Math.min(100, p));
    }

    /** "2026-11" becomes "Nov 26". */
    public static String monthLabel(String yearMonth) {
        try {
            return YearMonth.parse(yearMonth).format(DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH));
        } catch (DateTimeParseException | NullPointerException e) {
            return String.valueOf(yearMonth);
        }
    }
}
