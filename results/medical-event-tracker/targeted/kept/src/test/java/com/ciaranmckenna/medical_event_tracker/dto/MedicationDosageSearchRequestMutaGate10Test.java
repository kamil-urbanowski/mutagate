package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate10Test {

    private MedicationDosageSearchRequest withSchedules(List<DosageSchedule> schedules) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, schedules, null, null, null, null, null, null, null);
    }

    @Test
    void hasFiltersReflectsSchedulesOnly() {
        // Non-empty schedules alone counts as a filter
        assertTrue(withSchedules(List.of(DosageSchedule.AM)).hasFilters());
        assertTrue(withSchedules(List.of(DosageSchedule.AM, DosageSchedule.PM)).hasFilters());

        // Empty schedules is not a filter
        assertFalse(withSchedules(List.of()).hasFilters());

        // Null schedules is not a filter
        assertFalse(withSchedules(null).hasFilters());
    }
}
