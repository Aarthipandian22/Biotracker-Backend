package com.biotracker.dto;

import java.math.BigDecimal;

public record ParsedValue(
        String testName,
        BigDecimal value,
        String unit
) {
}
