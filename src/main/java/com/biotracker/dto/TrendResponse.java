package com.biotracker.dto;

import com.biotracker.entity.ResultFlag;

import java.math.BigDecimal;
import java.util.List;

public record TrendResponse(
        String testName,
        String unit,
        BigDecimal refLow,
        BigDecimal refHigh,
        BigDecimal latestValue,
        ResultFlag latestFlag,
        BigDecimal change,
        BigDecimal percentChange,
        String direction,
        List<TrendPoint> points
) {
}
