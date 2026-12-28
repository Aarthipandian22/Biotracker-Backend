package com.biotracker.service;

import com.biotracker.dto.TrendPoint;
import com.biotracker.dto.TrendResponse;
import com.biotracker.entity.TestResult;
import com.biotracker.entity.User;
import com.biotracker.repository.TestResultRepository;
import com.biotracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrendService {

    private final UserRepository userRepository;
    private final TestResultRepository testResultRepository;

    @Transactional(readOnly = true)
    public List<String> availableTests(String email) {
        return testResultRepository.findDistinctTestNamesByUserId(findUser(email).getId());
    }

    @Transactional(readOnly = true)
    public TrendResponse trend(String email, String testName) {
        if (testName == null || testName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please give a test name, e.g. ?test=HbA1c");
        }
        User user = findUser(email);
        List<TestResult> results = testResultRepository
                .findByUserIdAndTestNameIgnoreCaseOrderByTestDateAscIdAsc(user.getId(), testName.trim());
        if (results.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No results found for '" + testName + "'. Upload a report that contains it first");
        }

        List<TrendPoint> points = results.stream()
                .map(r -> new TrendPoint(r.getTestDate(), r.getValue(), r.getFlag(), r.getReport().getId()))
                .toList();

        List<BigDecimal> values = results.stream().map(TestResult::getValue).toList();
        TrendCalculator.Summary summary = TrendCalculator.summarize(values);
        TestResult latest = results.get(results.size() - 1);

        return new TrendResponse(
                latest.getTestName(), latest.getUnit(), latest.getRefLow(), latest.getRefHigh(),
                latest.getValue(), latest.getFlag(),
                summary.change(), summary.percentChange(), summary.direction(),
                points);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
