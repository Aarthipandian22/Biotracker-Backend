package com.biotracker.dto;

import com.biotracker.entity.ReportStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ReportDetailResponse(
        Long id,
        String fileName,
        ReportStatus status,
        LocalDate reportDate,
        LocalDateTime uploadedAt,
        List<TestResultResponse> results
) {
}
