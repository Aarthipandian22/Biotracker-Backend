package com.biotracker.dto;

import com.biotracker.entity.ResultFlag;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TestResultResponse(
        Long id,
        String testName,
        BigDecimal value,
        String unit,
        BigDecimal refLow,
        BigDecimal refHigh,
        ResultFlag flag,
        LocalDate testDate
) {
}
