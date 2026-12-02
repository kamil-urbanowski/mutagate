package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate2Test {

    private static MedicationDosageSearchRequest build(
            List<UUID> medicationIds,
            List<DosageSchedule> schedules,
            Boolean administered,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), medicationIds, schedules, administered,
                startDate, endDate, null, null, null, null);
    }

    @Test
    void hasFiltersReflectsEachCriterionIndependently() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 12, 0);

        // No criteria at all
        assertFalse(build(null, null, null, null, null).hasFilters());

        // Empty lists do not count as filters
        assertFalse(build(List.of(), List.of(), null, null, null).hasFilters());
        assertFalse(build(List.of(), null, null, null, null).hasFilters());
        assertFalse(build(null, List.of(), null, null, null).hasFilters());

        // Each criterion alone makes hasFilters true
        assertTrue(build(List.of(UUID.randomUUID()), null, null, null, null).hasFilters());
        assertTrue(build(null, List.of(DosageSchedule.AM), null, null, null).hasFilters());
        assertTrue(build(null, null, Boolean.FALSE, null, null).hasFilters());
        assertTrue(build(null, null, Boolean.TRUE, null, null).hasFilters());
        assertTrue(build(null, null, null, now, null).hasFilters());
        assertTrue(build(null, null, null, null, now).hasFilters());

        // Non-empty list combined with empty other list
        assertTrue(build(List.of(UUID.randomUUID()), List.of(), null, null, null).hasFilters());
        assertTrue(build(List.of(), List.of(DosageSchedule.PM), null, null, null).hasFilters());

        // Empty lists with another criterion still true
        assertTrue(build(List.of(), List.of(), Boolean.FALSE, null, null).hasFilters());
    }
}
