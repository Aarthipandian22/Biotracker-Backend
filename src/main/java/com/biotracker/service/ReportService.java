package com.biotracker.service;

import com.biotracker.dto.ParsedValue;
import com.biotracker.dto.ReportDetailResponse;
import com.biotracker.dto.ReportSummaryResponse;
import com.biotracker.dto.TestResultResponse;
import com.biotracker.entity.ReferenceRange;
import com.biotracker.entity.Report;
import com.biotracker.entity.ReportStatus;
import com.biotracker.entity.TestResult;
import com.biotracker.entity.User;
import com.biotracker.repository.ReferenceRangeRepository;
import com.biotracker.repository.ReportRepository;
import com.biotracker.repository.TestResultRepository;
import com.biotracker.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final TestResultRepository testResultRepository;
    private final ReferenceRangeRepository referenceRangeRepository;
    private final PdfTextService pdfTextService;
    private final FileStorageService fileStorageService;
    private final EntityManager entityManager;

    @Transactional
    public ReportDetailResponse upload(String email, MultipartFile file) {
        User user = findUser(email);

        // 1. Read the PDF. A bad file stops here with a 400, before anything is saved.
        String text = pdfTextService.extractText(file);

        // 2. Find the values and the date.
        List<ParsedValue> parsed = LabValueParser.parse(text);
        LocalDate testDate = LabDateParser.parse(text).orElse(LocalDate.now());

        // 3. Store the file and create the report.
        String storedName = fileStorageService.savePdf(file);
        Report report = Report.builder()
                .user(user)
                .fileName(cleanFileName(file.getOriginalFilename()))
                .filePath(storedName)
                .fileType("pdf")
                .status(parsed.isEmpty() ? ReportStatus.FAILED : ReportStatus.COMPLETED)
                .reportDate(testDate)
                .build();
        report = reportRepository.saveAndFlush(report);
        entityManager.refresh(report); // uploaded_at is filled in by the database

        // 4. Flag every value against its reference range and save.
        Map<String, ReferenceRange> ranges = referenceRangeRepository.findAll().stream()
                .collect(Collectors.toMap(ReferenceRange::getTestName, Function.identity()));

        List<TestResult> results = new ArrayList<>();
        for (ParsedValue v : parsed) {
            ReferenceRange range = ranges.get(v.testName());
            BigDecimal low = range != null ? range.getMinValue() : null;
            BigDecimal high = range != null ? range.getMaxValue() : null;
            String unit = v.unit() != null && v.unit().length() <= 30
                    ? v.unit()
                    : (range != null ? range.getUnit() : null);

            results.add(TestResult.builder()
                    .report(report)
                    .user(user)
                    .testName(v.testName())
                    .value(v.value())
                    .unit(unit)
                    .refLow(low)
                    .refHigh(high)
                    .flag(FlagCalculator.flag(v.value(), low, high))
                    .testDate(testDate)
                    .build());
        }
        List<TestResult> saved = testResultRepository.saveAll(results);

        return toDetail(report, saved);
    }

    @Transactional(readOnly = true)
    public List<ReportSummaryResponse> list(String email) {
        User user = findUser(email);
        return reportRepository.findByUserIdOrderByUploadedAtDesc(user.getId()).stream()
                .map(r -> new ReportSummaryResponse(
                        r.getId(), r.getFileName(), r.getStatus(), r.getReportDate(), r.getUploadedAt(),
                        testResultRepository.countByReportId(r.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ReportDetailResponse detail(String email, Long reportId) {
        User user = findUser(email);
        Report report = reportRepository.findByIdAndUserId(reportId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));
        return toDetail(report, testResultRepository.findByReportIdOrderByIdAsc(report.getId()));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private ReportDetailResponse toDetail(Report report, List<TestResult> results) {
        List<TestResultResponse> items = results.stream()
                .map(t -> new TestResultResponse(
                        t.getId(), t.getTestName(), t.getValue(), t.getUnit(),
                        t.getRefLow(), t.getRefHigh(), t.getFlag(), t.getTestDate()))
                .toList();
        return new ReportDetailResponse(
                report.getId(), report.getFileName(), report.getStatus(),
                report.getReportDate(), report.getUploadedAt(), items);
    }

    private String cleanFileName(String original) {
        String name = original == null || original.isBlank() ? "report.pdf" : original;
        name = name.replace("\\", "/");
        name = name.substring(name.lastIndexOf('/') + 1);
        return name.length() > 200 ? name.substring(0, 200) : name;
    }
}
