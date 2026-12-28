package com.biotracker.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Compares the latest value with the one before it. Plain Java, easy to test. */
public final class TrendCalculator {

    public record Summary(BigDecimal change, BigDecimal percentChange, String direction) {
    }

    private TrendCalculator() {
    }

    // values must be in date order, oldest first
    public static Summary summarize(List<BigDecimal> values) {
        if (values == null || values.size() < 2) {
            return new Summary(null, null, null);
        }
        BigDecimal latest = values.get(values.size() - 1);
        BigDecimal previous = values.get(values.size() - 2);

        BigDecimal change = latest.subtract(previous).setScale(2, RoundingMode.HALF_UP);
        BigDecimal percent = null;
        if (previous.signum() != 0) {
            percent = latest.subtract(previous)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(previous, 1, RoundingMode.HALF_UP);
        }

        String direction;
        int sign = latest.compareTo(previous);
        if (sign > 0) {
            direction = "UP";
        } else if (sign < 0) {
            direction = "DOWN";
        } else {
            direction = "STABLE";
        }
        return new Summary(change, percent, direction);
    }
}
