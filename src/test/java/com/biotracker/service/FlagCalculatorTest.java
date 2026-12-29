package com.biotracker.service;

import com.biotracker.entity.ResultFlag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlagCalculatorTest {

    private static final BigDecimal LOW = new BigDecimal("4.000");
    private static final BigDecimal HIGH = new BigDecimal("5.600");

    private static ResultFlag flag(String value, BigDecimal low, BigDecimal high) {
        return FlagCalculator.flag(new BigDecimal(value), low, high);
    }

    @Test
    void aboveTheRangeIsHigh() {
        assertEquals(ResultFlag.HIGH, flag("6.8", LOW, HIGH));
    }

    @Test
    void belowTheRangeIsLow() {
        assertEquals(ResultFlag.LOW, flag("3.9", LOW, HIGH));
    }

    @Test
    void insideTheRangeIsNormal() {
        assertEquals(ResultFlag.NORMAL, flag("5.0", LOW, HIGH));
    }

    @Test
    void theEdgesOfTheRangeAreNormal() {
        assertEquals(ResultFlag.NORMAL, flag("4", LOW, HIGH));
        assertEquals(ResultFlag.NORMAL, flag("5.6", LOW, HIGH));
    }

    @Test
    void rangesWithOnlyOneSideWork() {
        assertEquals(ResultFlag.HIGH, flag("250", null, new BigDecimal("200")));
        assertEquals(ResultFlag.NORMAL, flag("150", null, new BigDecimal("200")));
        assertEquals(ResultFlag.LOW, flag("10", new BigDecimal("12"), null));
    }

    @Test
    void noRangeMeansNormal() {
        assertEquals(ResultFlag.NORMAL, flag("1", null, null));
    }
}
