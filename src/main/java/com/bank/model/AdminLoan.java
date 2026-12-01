package com.bank.model;
import java.math.BigDecimal;
public record AdminLoan(int id, String name, String accountNo, BigDecimal amount, BigDecimal rate,
                        int months, BigDecimal emi, String appliedOn) { }
