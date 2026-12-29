package com.biotracker.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LabDateParserTest {

    @Test
    void collectionDateIsPreferredOverReportDate() {
        assertEquals(LocalDate.of(2026, 12, 12), LabDateParser.parse(SampleReports.TABLE).orElseThrow());
    }

    @Test
    void readsPlainDateLine() {
        assertEquals(LocalDate.of(2026, 12, 20), LabDateParser.parse(SampleReports.LINES).orElseThrow());
    }

    @Test
    void dayComesBeforeMonth() {
        assertEquals(LocalDate.of(2026, 4, 3), LabDateParser.parse("Date: 03/04/2026").orElseThrow());
    }

    @Test
    void readsMonthNamesAndIsoDates() {
        assertEquals(LocalDate.of(2026, 3, 5), LabDateParser.parse("Report Date: 5 March 2026").orElseThrow());
        assertEquals(LocalDate.of(2026, 11, 30), LabDateParser.parse("Collected: 2026-11-30").orElseThrow());
    }

    @Test
    void skipsDateOfBirth() {
        String text = "Date of Birth: 01/02/1990\nReport Date: 5 March 2026";

        assertEquals(LocalDate.of(2026, 3, 5), LabDateParser.parse(text).orElseThrow());
    }

    @Test
    void impossibleOrMissingDatesGiveEmpty() {
        assertFalse(LabDateParser.parse("Date: 31/02/2026").isPresent());
        assertFalse(LabDateParser.parse("no dates here").isPresent());
        assertFalse(LabDateParser.parse(null).isPresent());
    }
}
