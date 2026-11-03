package com.smartexpense.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionEntry(
        int id, int categoryId, String categoryName, BigDecimal amount,
        String type, LocalDate date, String description) { }