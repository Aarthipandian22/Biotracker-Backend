package com.biotracker.service;

import com.biotracker.dto.ParsedValue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabValueParserTest {

    private static ParsedValue find(List<ParsedValue> list, String name) {
        return list.stream().filter(v -> v.testName().equals(name)).findFirst().orElse(null);
    }

    private static void assertValue(List<ParsedValue> list, String name, String expected) {
        ParsedValue v = find(list, name);
        assertNotNull(v, name + " was not found");
        assertEquals(0, new BigDecimal(expected).compareTo(v.value()),
                name + " expected " + expected + " but was " + v.value());
    }

    @Test
    void readsAllEightTestsFromTableLayout() {
        List<ParsedValue> result = LabValueParser.parse(SampleReports.TABLE);

        assertEquals(8, result.size());
        assertValue(result, "HbA1c", "6.8");
        assertValue(result, "Fasting Glucose", "112");
        assertValue(result, "Total Cholesterol", "224");
        assertValue(result, "HDL Cholesterol", "38");
        assertValue(result, "Hemoglobin", "11.2");
        assertValue(result, "TSH", "2.4");
        assertEquals("%", find(result, "HbA1c").unit());
        assertEquals("mg/dL", find(result, "Fasting Glucose").unit());
        assertEquals("uIU/mL", find(result, "TSH").unit());
    }

    @Test
    void readsAllEightTestsFromLineLayoutAndOtherSpellings() {
        List<ParsedValue> result = LabValueParser.parse(SampleReports.LINES);

        assertEquals(8, result.size());
        assertValue(result, "HbA1c", "5.4");           // "Glycated Haemoglobin (HbA1c)"
        assertValue(result, "Fasting Glucose", "92");  // "Fasting Blood Sugar"
        assertValue(result, "Total Cholesterol", "186"); // "Cholesterol, Total"
        assertValue(result, "Triglycerides", "188");
        assertValue(result, "Hemoglobin", "14.1");     // "Haemoglobin"
    }

    @Test
    void doesNotConfuseHbA1cWithHemoglobin() {
        List<ParsedValue> result = LabValueParser.parse(
                "Hemoglobin A1c : 7.1 %\nHemoglobin 13.5 g/dL 13.0 - 17.0");

        assertEquals(2, result.size());
        assertValue(result, "HbA1c", "7.1");
        assertValue(result, "Hemoglobin", "13.5");
    }

    @Test
    void ignoresRelatedTestsAndRatios() {
        String text = String.join("\n",
                "Mean Corpuscular Haemoglobin (MCH) 29.1 pg",
                "Total Cholesterol / HDL Ratio 4.2",
                "Non-HDL Cholesterol 150 mg/dL",
                "VLDL Cholesterol 20 mg/dL",
                "HDL Cholesterol 45 mg/dL");

        List<ParsedValue> result = LabValueParser.parse(text);

        assertEquals(1, result.size());
        assertValue(result, "HDL Cholesterol", "45");
    }

    @Test
    void handlesWindowsLineEndings() {
        List<ParsedValue> result = LabValueParser.parse(
                SampleReports.TABLE.replace("\n", "\r\n"));

        assertEquals(8, result.size());
    }

    @Test
    void firstOccurrenceWins() {
        List<ParsedValue> result = LabValueParser.parse("TSH 2.4 uIU/mL\nTSH 9.9 uIU/mL");

        assertEquals(1, result.size());
        assertValue(result, "TSH", "2.4");
    }

    @Test
    void emptyOrNullTextGivesEmptyList() {
        assertTrue(LabValueParser.parse("").isEmpty());
        assertTrue(LabValueParser.parse("   ").isEmpty());
        assertTrue(LabValueParser.parse(null).isEmpty());
    }

    @Test
    void textWithoutKnownTestsGivesEmptyList() {
        assertTrue(LabValueParser.parse("Patient name: Test\nThanks for visiting").isEmpty());
    }

    @Test
    void unitIsNullWhenTheNextWordIsAFlag() {
        List<ParsedValue> result = LabValueParser.parse("TSH 2.4 HIGH");

        assertEquals(1, result.size());
        assertNull(result.get(0).unit());
    }
}
