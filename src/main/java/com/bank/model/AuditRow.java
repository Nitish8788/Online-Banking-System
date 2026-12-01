package com.bank.model;
public record AuditRow(String actor, String action, String details, String createdAt) { }
