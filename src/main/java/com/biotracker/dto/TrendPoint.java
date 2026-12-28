package com.biotracker.dto;

import com.biotracker.entity.ResultFlag;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TrendPoint(
        LocalDate date,
        BigDecimal value,
        ResultFlag flag,
        Long reportId
) {
}
