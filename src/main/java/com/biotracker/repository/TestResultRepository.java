package com.biotracker.repository;

import com.biotracker.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findByReportId(Long reportId);

    List<TestResult> findByUserIdAndTestNameOrderByTestDateAsc(Long userId, String testName);
}
