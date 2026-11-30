package com.bank.model;
import java.math.BigDecimal;
public record Txn(String type, BigDecimal amount, String description, String createdAt) { }
