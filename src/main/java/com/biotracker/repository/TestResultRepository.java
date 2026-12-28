package com.biotracker.repository;

import com.biotracker.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findByReportIdOrderByIdAsc(Long reportId);

    long countByReportId(Long reportId);

    List<TestResult> findByUserIdAndTestNameIgnoreCaseOrderByTestDateAscIdAsc(Long userId, String testName);

    @Query("select distinct t.testName from TestResult t where t.user.id = :userId order by t.testName")
    List<String> findDistinctTestNamesByUserId(@Param("userId") Long userId);
}
