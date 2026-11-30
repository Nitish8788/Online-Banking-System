package com.bank.model;
/** Business-rule failure (e.g. insufficient balance) shown to the user. */
public class BankException extends Exception {
    public BankException(String message) { super(message); }
}
