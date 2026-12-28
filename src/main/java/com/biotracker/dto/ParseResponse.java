package com.biotracker.dto;

import java.util.List;

public record ParseResponse(
        String fileName,
        int count,
        List<ParsedValue> results
) {
}
