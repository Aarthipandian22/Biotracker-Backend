package com.biotracker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "test_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "test_name", nullable = false, length = 100)
    private String testName;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal value;

    @Column(length = 30)
    private String unit;

    @Column(name = "ref_low", precision = 12, scale = 3)
    private BigDecimal refLow;

    @Column(name = "ref_high", precision = 12, scale = 3)
    private BigDecimal refHigh;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private ResultFlag flag = ResultFlag.NORMAL;

    @Column(name = "test_date", nullable = false)
    private LocalDate testDate;
}
