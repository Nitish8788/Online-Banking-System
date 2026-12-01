package com.bank.model;
import java.math.BigDecimal;
public record AdminTxn(String accountNo, String type, BigDecimal amount, String description, String createdAt) { }
