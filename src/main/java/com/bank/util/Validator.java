package com.bank.util;

import com.bank.model.BankException;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
}
