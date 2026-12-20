package com.biotracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DailyEntryResponse(
        Long id,
        String entryType,
        BigDecimal value,
        String unit,
        String note,
        LocalDateTime recordedAt
) {
}
