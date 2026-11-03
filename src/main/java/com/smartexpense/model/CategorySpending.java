package com.smartexpense.model;

import java.math.BigDecimal;

public record CategorySpending(String category, BigDecimal amount) { }