package com.biotracker.controller;

import com.biotracker.dto.ExtractedTextResponse;
import com.biotracker.dto.ParseResponse;
import com.biotracker.dto.ParsedValue;
import com.biotracker.service.LabValueParser;
import com.biotracker.service.PdfTextService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final PdfTextService pdfTextService;

    // Step 11: show the raw text of a PDF
    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ExtractedTextResponse extract(@RequestParam("file") MultipartFile file) {
        String text = pdfTextService.extractText(file);
        String trimmed = text.trim();
        boolean likelyScanned = trimmed.length() < 50;
        return new ExtractedTextResponse(file.getOriginalFilename(), trimmed.length(), likelyScanned, trimmed);
    }

    // Step 12: find the test values in a PDF
    @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ParseResponse parse(@RequestParam("file") MultipartFile file) {
        String text = pdfTextService.extractText(file);
        List<ParsedValue> values = LabValueParser.parse(text);
        return new ParseResponse(file.getOriginalFilename(), values.size(), values);
    }
}
