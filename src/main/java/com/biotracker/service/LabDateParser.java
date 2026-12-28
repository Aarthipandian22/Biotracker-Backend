package com.biotracker.service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds the test date in report text. Day comes before month (Indian style: 20/12/2026). */
public final class LabDateParser {

    // Most useful first: the sample collection date matters most for trends.
    private static final List<String> KEYWORDS = List.of(
            "sample collected", "collection date", "collected on", "collected",
            "report date", "reported on", "reported", "date");

    private static final List<String> MONTHS = List.of(
            "jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec");

    private static final Pattern DATE = Pattern.compile(
            "(\\d{4})-(\\d{1,2})-(\\d{1,2})"
                    + "|(\\d{1,2})[-/. ]([A-Za-z]{3,9})[-/. ,]+(\\d{4})"
                    + "|(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{4})");

    private LabDateParser() {
    }

    public static Optional<LocalDate> parse(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        String lower = text.toLowerCase();
        for (String keyword : KEYWORDS) {
            Matcher k = Pattern.compile(Pattern.quote(keyword)).matcher(lower);
            while (k.find()) {
                String after = text.substring(k.end(), Math.min(text.length(), k.end() + 40));
                if (after.toLowerCase().matches("(?s)^\\s*of\\s*birth.*")) {
                    continue; // "Date of Birth" is not the test date
                }
                Matcher d = DATE.matcher(after);
                if (d.find()) {
                    Optional<LocalDate> date = toDate(d);
                    if (date.isPresent()) {
                        return date;
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<LocalDate> toDate(Matcher d) {
        try {
            if (d.group(1) != null) {
                return Optional.of(LocalDate.of(
                        Integer.parseInt(d.group(1)), Integer.parseInt(d.group(2)), Integer.parseInt(d.group(3))));
            }
            if (d.group(4) != null) {
                int month = MONTHS.indexOf(d.group(5).substring(0, 3).toLowerCase()) + 1;
                if (month == 0) {
                    return Optional.empty();
                }
                return Optional.of(LocalDate.of(
                        Integer.parseInt(d.group(6)), month, Integer.parseInt(d.group(4))));
            }
            return Optional.of(LocalDate.of(
                    Integer.parseInt(d.group(9)), Integer.parseInt(d.group(8)), Integer.parseInt(d.group(7))));
        } catch (DateTimeException | NumberFormatException e) {
            return Optional.empty();
        }
    }
}
