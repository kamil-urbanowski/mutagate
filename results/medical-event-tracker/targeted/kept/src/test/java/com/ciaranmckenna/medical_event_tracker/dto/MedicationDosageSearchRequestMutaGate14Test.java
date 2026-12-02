package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate14Test {

    private MedicationDosageSearchRequest build(LocalDateTime start, LocalDateTime end) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, start, end, null, null, null, null);
    }

    @Test
    void isValidDateRangeHandlesAllNullAndOrderingCombinations() {
        LocalDateTime earlier = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime later = LocalDateTime.of(2024, 1, 2, 8, 0);

        // both set, start before end -> valid
        assertTrue(build(earlier, later).isValidDateRange());

        // both set, equal -> valid
        assertTrue(build(earlier, earlier).isValidDateRange());

        // both set, start after end -> invalid
        assertFalse(build(later, earlier).isValidDateRange());

        // only one set, or none -> valid
        assertTrue(build(earlier, null).isValidDateRange());
        assertTrue(build(null, earlier).isValidDateRange());
        assertTrue(build(null, null).isValidDateRange());
    }
}
