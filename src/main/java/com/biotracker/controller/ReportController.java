package com.biotracker.controller;

import com.biotracker.dto.ExtractedTextResponse;
import com.biotracker.dto.ParseResponse;
import com.biotracker.dto.ParsedValue;
import com.biotracker.dto.ReportDetailResponse;
import com.biotracker.dto.ReportSummaryResponse;
import com.biotracker.service.LabValueParser;
import com.biotracker.service.PdfTextService;
import com.biotracker.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final PdfTextService pdfTextService;
    private final ReportService reportService;

    // Step 13: upload a report. Saves the file, finds the values, flags them, stores everything.
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ReportDetailResponse upload(@RequestParam("file") MultipartFile file,
                                       Authentication authentication) {
        return reportService.upload(authentication.getName(), file);
    }

    @GetMapping
    public List<ReportSummaryResponse> list(Authentication authentication) {
        return reportService.list(authentication.getName());
    }

    @GetMapping("/{id}")
    public ReportDetailResponse detail(@PathVariable Long id, Authentication authentication) {
        return reportService.detail(authentication.getName(), id);
    }

    // Step 11 (debug): show the raw text of a PDF
    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ExtractedTextResponse extract(@RequestParam("file") MultipartFile file) {
        String text = pdfTextService.extractText(file);
        String trimmed = text.trim();
        boolean likelyScanned = trimmed.length() < 50;
        return new ExtractedTextResponse(file.getOriginalFilename(), trimmed.length(), likelyScanned, trimmed);
    }

    // Step 12 (debug): find the values in a PDF without saving anything
    @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ParseResponse parse(@RequestParam("file") MultipartFile file) {
        String text = pdfTextService.extractText(file);
        List<ParsedValue> values = LabValueParser.parse(text);
        return new ParseResponse(file.getOriginalFilename(), values.size(), values);
    }
}
