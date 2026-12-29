package com.biotracker.service;

/** Text as it comes out of the sample lab PDFs, so tests need no files. */
final class SampleReports {

    static final String TABLE = """
            SAMPLE DIAGNOSTICS LAB
            Patient Name: Test Patient   Age/Sex: 34 / Female
            Sample Collected: 12-Dec-2026    Report Date: 13-Dec-2026
            BIOCHEMISTRY AND HORMONE PANEL
            Test Name                  Result   Unit    Reference Range   Flag
            Glycosylated Hemoglobin (HbA1c)   6.8    %       4.0 - 5.6    HIGH
            Fasting Glucose            112      mg/dL   70 - 99           HIGH
            Total Cholesterol          224      mg/dL   0 - 200           HIGH
            LDL Cholesterol            142      mg/dL   0 - 100           HIGH
            HDL Cholesterol            38       mg/dL   40 - 60           LOW
            Triglycerides              148      mg/dL   0 - 150
            Hemoglobin                 11.2     g/dL    12.0 - 15.5       LOW
            TSH                        2.4      uIU/mL  0.4 - 4.0
            -- End of report --
            """;

    static final String LINES = """
            HEALTHCHECK SAMPLE CENTRE (fictional)
            Name: Test Patient    Age: 52    Gender: Male
            Date: 20/12/2026
            Glycated Haemoglobin (HbA1c) : 5.4 % (Normal: 4.0 - 5.6)
            Fasting Blood Sugar : 92 mg/dL (Normal: 70 - 99)
            Cholesterol, Total : 186 mg/dL (Desirable: < 200)
            LDL Cholesterol : 96 mg/dL (Optimal: < 100)
            HDL Cholesterol : 52 mg/dL (Normal: 40 - 60)
            Triglycerides : 188 mg/dL (Normal: < 150)
            Haemoglobin : 14.1 g/dL (Normal: 13.0 - 17.0)
            TSH : 5.8 uIU/mL (Normal: 0.4 - 4.0)
            """;

    private SampleReports() {
    }
}
