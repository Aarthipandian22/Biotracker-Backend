package com.biotracker.dto;

public record ExtractedTextResponse(
        String fileName,
        int characters,
        boolean likelyScanned,
        String text
) {
}
