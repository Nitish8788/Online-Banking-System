package com.bank.model;
import java.math.BigDecimal;
public record Account(int id, String accountNo, BigDecimal balance, boolean frozen) { }
