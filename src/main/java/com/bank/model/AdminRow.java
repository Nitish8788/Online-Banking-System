package com.bank.model;
import java.math.BigDecimal;
/** One row of the admin user list. Account fields are null/0 for users without an account (admin). */
public record AdminRow(int userId, String name, String email, String role,
                       int accountId, String accountNo, BigDecimal balance, String status) { }
