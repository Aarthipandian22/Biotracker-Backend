package com.biotracker.service;

import com.biotracker.dto.DailyEntryRequest;
import com.biotracker.dto.DailyEntryResponse;
import com.biotracker.entity.DailyEntry;
import com.biotracker.entity.User;
import com.biotracker.repository.DailyEntryRepository;
import com.biotracker.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DailyEntryService {

    private final DailyEntryRepository entryRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    @Transactional
    public DailyEntryResponse create(String email, DailyEntryRequest request) {
        User user = findUser(email);

        DailyEntry entry = DailyEntry.builder()
                .user(user)
                .entryType(request.entryType())
                .value(request.value())
                .unit(request.unit())
                .note(request.note())
                .build();

        entryRepository.saveAndFlush(entry);
        // recorded_at is filled in by the database, so reload it
        entityManager.refresh(entry);
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public List<DailyEntryResponse> list(String email, String type) {
        User user = findUser(email);

        List<DailyEntry> entries = (type == null || type.isBlank())
                ? entryRepository.findByUserIdOrderByRecordedAtDesc(user.getId())
                : entryRepository.findByUserIdAndEntryTypeOrderByRecordedAtDesc(
                        user.getId(), type.trim().toUpperCase());

        return entries.stream().map(this::toResponse).toList();
    }

    @Transactional
    public void delete(String email, Long id) {
        User user = findUser(email);

        DailyEntry entry = entryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Entry not found"));

        entryRepository.delete(entry);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private DailyEntryResponse toResponse(DailyEntry e) {
        return new DailyEntryResponse(
                e.getId(), e.getEntryType(), e.getValue(),
                e.getUnit(), e.getNote(), e.getRecordedAt());
    }
}
