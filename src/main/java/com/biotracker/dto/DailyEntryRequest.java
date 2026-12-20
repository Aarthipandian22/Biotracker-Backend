package com.biotracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DailyEntryRequest(
        @NotBlank(message = "Entry type is required")
        @Pattern(regexp = "WEIGHT|BLOOD_SUGAR|SYSTOLIC_BP|DIASTOLIC_BP|HEART_RATE|SLEEP_HOURS|WATER_ML",
                message = "Entry type must be one of: WEIGHT, BLOOD_SUGAR, SYSTOLIC_BP, DIASTOLIC_BP, HEART_RATE, SLEEP_HOURS, WATER_ML")
        String entryType,

        @NotNull(message = "Value is required")
        @DecimalMin(value = "0.0", message = "Value cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "Value can have at most 2 decimal places")
        BigDecimal value,

        @Size(max = 20, message = "Unit is too long")
        String unit,

        @Size(max = 255, message = "Note is too long")
        String note
) {
}
