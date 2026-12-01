package com.bank.util;

import com.bank.model.BankException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Input validation shared by servlets (kept separate so it is easy to unit test). */
public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("10000000");

    private Validator() { }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidName(String name) {
        return name != null && !name.isBlank() && name.trim().length() <= 100;
    }

    /** True for dates in yyyy-MM-dd format (what an HTML date input sends). */
    public static boolean isValidDate(String text) {
        if (text == null || text.isBlank()) return false;
        try {
            LocalDate.parse(text.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /** Parses an amount string to a positive value with 2 decimals, or throws a user-friendly error. */
    public static BigDecimal parseAmount(String text) throws BankException {
        if (text == null || text.isBlank()) throw new BankException("Enter a valid amount.");
        BigDecimal amt;
        try {
            amt = new BigDecimal(text.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new BankException("Enter a valid amount.");
        }
        if (amt.signum() <= 0) throw new BankException("Amount must be greater than zero.");
        if (amt.compareTo(MAX_AMOUNT) > 0) throw new BankException("Amount is too large.");
        return amt;
    }

    /** Parses a whole number (months, ids) or throws a user-friendly error. */
    public static int parseInt(String text, String what) throws BankException {
        try {
            return Integer.parseInt(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            throw new BankException("Enter a valid " + what + ".");
        }
    }
}
