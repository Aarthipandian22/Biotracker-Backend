package com.biotracker.service;

import com.biotracker.dto.ReportDetailResponse;
import com.biotracker.dto.TestResultResponse;
import com.biotracker.entity.ReferenceRange;
import com.biotracker.entity.Report;
import com.biotracker.entity.ReportStatus;
import com.biotracker.entity.ResultFlag;
import com.biotracker.entity.User;
import com.biotracker.repository.ReferenceRangeRepository;
import com.biotracker.repository.ReportRepository;
import com.biotracker.repository.TestResultRepository;
import com.biotracker.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private ReportRepository reportRepository;
    @Mock
    private TestResultRepository testResultRepository;
    @Mock
    private ReferenceRangeRepository referenceRangeRepository;
    @Mock
    private PdfTextService pdfTextService;
    @Mock
    private FileStorageService fileStorageService;
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ReportService reportService;

    private final MockMultipartFile file =
            new MockMultipartFile("file", "lab.pdf", "application/pdf", new byte[]{1, 2, 3});

    private static ReferenceRange range(String name, String unit, String min, String max) {
        return ReferenceRange.builder()
                .testName(name).unit(unit)
                .minValue(min == null ? null : new BigDecimal(min))
                .maxValue(max == null ? null : new BigDecimal(max))
                .build();
    }

    private void arrange(String pdfText, List<ReferenceRange> ranges) {
        User user = User.builder().id(1L).email("aarthi@example.com").build();
        when(userRepository.findByEmail("aarthi@example.com")).thenReturn(Optional.of(user));
        when(pdfTextService.extractText(any())).thenReturn(pdfText);
        when(fileStorageService.savePdf(any())).thenReturn("stored.pdf");
        when(reportRepository.saveAndFlush(any(Report.class))).thenAnswer(inv -> inv.getArgument(0));
        when(referenceRangeRepository.findAll()).thenReturn(ranges);
        when(testResultRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
    }

    private static TestResultResponse result(ReportDetailResponse r, String name) {
        return r.results().stream().filter(t -> t.testName().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void uploadFlagsEachValueAgainstItsReferenceRange() {
        arrange(SampleReports.TABLE, List.of(
                range("HbA1c", "%", "4.000", "5.600"),
                range("HDL Cholesterol", "mg/dL", "40.000", "100.000"),
                range("TSH", "mIU/L", "0.400", "4.000")));

        ReportDetailResponse response = reportService.upload("aarthi@example.com", file);

        assertEquals(ReportStatus.COMPLETED, response.status());
        assertEquals(LocalDate.of(2026, 12, 12), response.reportDate());
        assertEquals("lab.pdf", response.fileName());
        assertEquals(8, response.results().size());

        assertEquals(ResultFlag.HIGH, result(response, "HbA1c").flag());
        assertEquals(ResultFlag.LOW, result(response, "HDL Cholesterol").flag());
        assertEquals(ResultFlag.NORMAL, result(response, "TSH").flag());
        assertEquals(0, new BigDecimal("4.000").compareTo(result(response, "HbA1c").refLow()));
    }

    @Test
    void testsWithoutAReferenceRangeAreSavedAsNormal() {
        arrange(SampleReports.TABLE, List.of());

        ReportDetailResponse response = reportService.upload("aarthi@example.com", file);

        TestResultResponse total = result(response, "Total Cholesterol");
        assertEquals(ResultFlag.NORMAL, total.flag());
        assertNull(total.refLow());
        assertNull(total.refHigh());
        assertNotNull(total.value());
    }

    @Test
    void reportWithNoKnownTestsIsMarkedFailed() {
        arrange("Thank you for visiting our centre", List.of());

        ReportDetailResponse response = reportService.upload("aarthi@example.com", file);

        assertEquals(ReportStatus.FAILED, response.status());
        assertTrue(response.results().isEmpty());
    }

    @Test
    void unknownUserIsRejectedWithUnauthorized() {
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reportService.upload("ghost@example.com", file));

        assertEquals(401, ex.getStatusCode().value());
    }
}
