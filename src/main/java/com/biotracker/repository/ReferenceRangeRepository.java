package com.biotracker.repository;

import com.biotracker.entity.ReferenceRange;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReferenceRangeRepository extends JpaRepository<ReferenceRange, Long> {

    Optional<ReferenceRange> findByTestNameIgnoreCase(String testName);
}
