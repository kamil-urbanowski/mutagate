package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate15Test {

    private MedicationDosageSearchRequest request(LocalDateTime start, LocalDateTime end) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, start, end, null, null, null, null);
    }

    @Test
    void isValidDateRangeHandlesBeforeEqualAndAfter() {
        LocalDateTime earlier = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime later = LocalDateTime.of(2024, 1, 2, 10, 0);

        assertTrue(request(earlier, later).isValidDateRange());
        assertTrue(request(earlier, earlier).isValidDateRange());
        assertFalse(request(later, earlier).isValidDateRange());
    }
}
