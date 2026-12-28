package com.biotracker.dto;

import com.biotracker.entity.ReportStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReportSummaryResponse(
        Long id,
        String fileName,
        ReportStatus status,
        LocalDate reportDate,
        LocalDateTime uploadedAt,
        long resultCount
) {
}
