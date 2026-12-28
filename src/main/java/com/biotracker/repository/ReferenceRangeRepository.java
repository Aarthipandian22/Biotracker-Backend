package com.biotracker.repository;

import com.biotracker.entity.ReferenceRange;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferenceRangeRepository extends JpaRepository<ReferenceRange, Long> {
}
