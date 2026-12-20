package com.biotracker.repository;

import com.biotracker.entity.DailyEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DailyEntryRepository extends JpaRepository<DailyEntry, Long> {

    List<DailyEntry> findByUserIdOrderByRecordedAtDesc(Long userId);

    List<DailyEntry> findByUserIdAndEntryTypeOrderByRecordedAtDesc(Long userId, String entryType);

    Optional<DailyEntry> findByIdAndUserId(Long id, Long userId);
}
