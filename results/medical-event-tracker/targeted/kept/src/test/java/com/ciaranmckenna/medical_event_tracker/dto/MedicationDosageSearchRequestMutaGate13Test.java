package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate13Test {

    private static MedicationDosageSearchRequest request(LocalDateTime start, LocalDateTime end) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, start, end, null, null, null, null);
    }

    @Test
    void isValidDateRangeHandlesNullAndOrderedDates() {
        LocalDateTime earlier = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime later = LocalDateTime.of(2024, 1, 2, 10, 0);

        // Both set, start before end: valid
        assertTrue(request(earlier, later).isValidDateRange());

        // Both set, equal: valid
        assertTrue(request(earlier, earlier).isValidDateRange());

        // Both set, start after end: invalid
        assertFalse(request(later, earlier).isValidDateRange());

        // Only one or neither set: valid
        assertTrue(request(earlier, null).isValidDateRange());
        assertTrue(request(null, later).isValidDateRange());
        assertTrue(request(null, null).isValidDateRange());
    }
}
