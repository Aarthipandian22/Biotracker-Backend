package com.biotracker.controller;

import com.biotracker.dto.TrendResponse;
import com.biotracker.service.TrendService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trends")
@RequiredArgsConstructor
public class TrendController {

    private final TrendService trendService;

    // Which tests does this user have results for?
    @GetMapping("/tests")
    public List<String> tests(Authentication authentication) {
        return trendService.availableTests(authentication.getName());
    }

    // One test over time, e.g. /api/trends?test=HbA1c
    @GetMapping
    public TrendResponse trend(@RequestParam("test") String test, Authentication authentication) {
        return trendService.trend(authentication.getName(), test);
    }
}
