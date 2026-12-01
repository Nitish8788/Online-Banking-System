package com.bank.model;
import java.math.BigDecimal;
public record Loan(int id, BigDecimal amount, BigDecimal rate, int months, BigDecimal emi, String status, String appliedOn) { }
