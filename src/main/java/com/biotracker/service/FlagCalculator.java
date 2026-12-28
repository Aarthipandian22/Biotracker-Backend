package com.biotracker.service;

import com.biotracker.entity.ResultFlag;

import java.math.BigDecimal;

public final class FlagCalculator {

    private FlagCalculator() {
    }

    // low or high may be null (a range can have only one side)
    public static ResultFlag flag(BigDecimal value, BigDecimal low, BigDecimal high) {
        if (value == null) {
            return ResultFlag.NORMAL;
        }
        if (low != null && value.compareTo(low) < 0) {
            return ResultFlag.LOW;
        }
        if (high != null && value.compareTo(high) > 0) {
            return ResultFlag.HIGH;
        }
        return ResultFlag.NORMAL;
    }
}
