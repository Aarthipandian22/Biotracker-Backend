package com.biotracker.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TrendCalculatorTest {

    private static BigDecimal n(String s) {
        return new BigDecimal(s);
    }

    @Test
    void fallingValuesGiveDown() {
        TrendCalculator.Summary s = TrendCalculator.summarize(List.of(n("7.4"), n("7.1"), n("6.8")));

        assertEquals("DOWN", s.direction());
        assertEquals(0, n("-0.30").compareTo(s.change()));
        assertEquals(0, n("-4.2").compareTo(s.percentChange()));
    }

    @Test
    void risingValuesGiveUp() {
        TrendCalculator.Summary s = TrendCalculator.summarize(List.of(n("5.0"), n("5.5")));

        assertEquals("UP", s.direction());
        assertEquals(0, n("10.0").compareTo(s.percentChange()));
    }

    @Test
    void equalValuesGiveStable() {
        assertEquals("STABLE", TrendCalculator.summarize(List.of(n("5.0"), n("5.00"))).direction());
    }

    @Test
    void oneValueHasNoTrend() {
        TrendCalculator.Summary s = TrendCalculator.summarize(List.of(n("5.0")));

        assertNull(s.direction());
        assertNull(s.change());
    }

    @Test
    void previousValueOfZeroGivesNoPercent() {
        TrendCalculator.Summary s = TrendCalculator.summarize(List.of(n("0"), n("3")));

        assertEquals("UP", s.direction());
        assertNull(s.percentChange());
    }
}
