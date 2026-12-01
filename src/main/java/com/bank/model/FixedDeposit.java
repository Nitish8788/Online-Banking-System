package com.bank.model;
import java.math.BigDecimal;
public record FixedDeposit(int id, BigDecimal amount, BigDecimal rate, int months,
                           BigDecimal maturityAmount, String maturesOn, String status, boolean matured) { }
