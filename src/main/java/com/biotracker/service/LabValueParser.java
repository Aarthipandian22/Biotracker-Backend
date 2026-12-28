package com.biotracker.service;

import com.biotracker.dto.ParsedValue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds known lab tests and their values in plain report text.
 * Plain Java on purpose (no Spring), so it is easy to unit test.
 */
public final class LabValueParser {

    private record TestDef(String name, Pattern alias) {
    }

    private static Pattern p(String regex) {
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
    }

    // ORDER MATTERS: the first test that matches a line wins.
    // HbA1c is before Hemoglobin, LDL/HDL are before Total Cholesterol.
    // The names must match test_name in the reference_ranges table.
    private static final List<TestDef> TESTS = List.of(
            new TestDef("HbA1c", p(
                    "(?:glyc\\w*\\s+)?h(?:a)?emoglobin\\s*a1c"
                            + "|glyc\\w*\\s+h(?:a)?emoglobin(?:\\s*\\(\\s*hba1c\\s*\\))?"
                            + "|\\bhba1c\\b|\\ba1c\\b")),
            new TestDef("Fasting Glucose", p(
                    "fasting\\s+(?:blood\\s+)?(?:glucose|sugar)(?:\\s*\\(\\s*fbs\\s*\\))?|\\bfbs\\b")),
            new TestDef("LDL Cholesterol", p("\\bldl\\b(?:[\\s-]*cholesterol)?")),
            new TestDef("HDL Cholesterol", p("\\bhdl\\b(?:[\\s-]*cholesterol)?")),
            new TestDef("Total Cholesterol", p(
                    "(?:total\\s+cholesterol|cholesterol\\s*,?\\s*total)")),
            new TestDef("Triglycerides", p("triglycerides?")),
            new TestDef("Hemoglobin", p("(?<!corpuscular\\s)h(?:a)?emoglobin")),
            new TestDef("TSH", p(
                    "thyroid\\s+stimulating\\s+hormone(?:\\s*\\(\\s*tsh\\s*\\))?|\\btsh\\b"))
    );

    private static final Pattern NUMBER = Pattern.compile("(?<![\\d.])(\\d+(?:\\.\\d+)?)");
    private static final Pattern UNIT = Pattern.compile("^\\s*(%|[a-zA-Z]+(?:/[a-zA-Z0-9]+)?)");
    private static final Pattern NOT_A_UNIT = Pattern.compile("(?i)^(high|low|normal|h|l|abnormal|critical)$");

    // Lines about ratios or related-but-different tests must never be read as a value.
    private static final Pattern SKIP_LINE = p("\\bratio\\b|non[\\s-]?hdl|\\bvldl\\b");

    private LabValueParser() {
    }

    public static List<ParsedValue> parse(String text) {
        Map<String, ParsedValue> found = new LinkedHashMap<>();
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }

        for (String rawLine : text.split("\\R")) {
            String line = rawLine.replaceAll("\\s+", " ").trim();
            if (line.isEmpty() || SKIP_LINE.matcher(line).find()) {
                continue;
            }
            for (TestDef def : TESTS) {
                Matcher alias = def.alias().matcher(line);
                if (!alias.find()) {
                    continue;
                }
                // This line belongs to this test (even if no value is found, stop here).
                if (!found.containsKey(def.name())) {
                    ParsedValue value = readValue(def.name(), line.substring(alias.end()));
                    if (value != null) {
                        found.put(def.name(), value);
                    }
                }
                break;
            }
        }
        return new ArrayList<>(found.values());
    }

    private static ParsedValue readValue(String testName, String afterAlias) {
        Matcher num = NUMBER.matcher(afterAlias);
        if (!num.find()) {
            return null;
        }
        BigDecimal value = new BigDecimal(num.group(1));

        String unit = null;
        Matcher u = UNIT.matcher(afterAlias.substring(num.end()));
        if (u.find() && !NOT_A_UNIT.matcher(u.group(1)).matches()) {
            unit = u.group(1);
        }
        return new ParsedValue(testName, value, unit);
    }
}
