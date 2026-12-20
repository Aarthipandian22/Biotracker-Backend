package com.biotracker.controller;

import com.biotracker.dto.DailyEntryRequest;
import com.biotracker.dto.DailyEntryResponse;
import com.biotracker.service.DailyEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/entries")
@RequiredArgsConstructor
public class DailyEntryController {

    private final DailyEntryService entryService;

    @PostMapping
    public ResponseEntity<DailyEntryResponse> create(
            Authentication authentication,
            @Valid @RequestBody DailyEntryRequest request) {
        DailyEntryResponse created = entryService.create(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<DailyEntryResponse> list(
            Authentication authentication,
            @RequestParam(name = "type", required = false) String type) {
        return entryService.list(authentication.getName(), type);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            Authentication authentication,
            @PathVariable("id") Long id) {
        entryService.delete(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
