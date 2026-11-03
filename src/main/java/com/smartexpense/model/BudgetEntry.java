package com.smartexpense.model;

import java.math.BigDecimal;

public record BudgetEntry(int id, int categoryId, String categoryName,
                          BigDecimal budgetAmount, BigDecimal spent, String month) { }