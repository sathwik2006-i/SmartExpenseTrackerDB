package com.smartexpense.model;

import java.math.BigDecimal;

public record DashboardSummary(BigDecimal income, BigDecimal expenses, BigDecimal balance) { }