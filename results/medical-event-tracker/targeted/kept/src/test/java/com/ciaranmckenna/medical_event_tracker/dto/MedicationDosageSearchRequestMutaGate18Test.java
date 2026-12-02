package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate18Test {

    private MedicationDosageSearchRequest build(LocalDateTime start, LocalDateTime end) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, start, end, null, null, null, null);
    }

    @Test
    void isValidDateRangeReflectsOrderingOfDates() {
        LocalDateTime earlier = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime later = LocalDateTime.of(2024, 1, 2, 10, 0);

        assertTrue(build(earlier, later).isValidDateRange());
        assertTrue(build(earlier, earlier).isValidDateRange());
        assertFalse(build(later, earlier).isValidDateRange());
        assertTrue(build(null, earlier).isValidDateRange());
        assertTrue(build(earlier, null).isValidDateRange());
    }
}
