package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate3Test {

    private MedicationDosageSearchRequest build(LocalDateTime start, LocalDateTime end) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, start, end, null, null, null, null);
    }

    @Test
    void isValidDateRangeCoversAllBoundaryCases() {
        LocalDateTime base = LocalDateTime.of(2024, 5, 10, 12, 0, 0);

        // start before end
        assertTrue(build(base, base.plusNanos(1)).isValidDateRange());
        assertTrue(build(base, base.plusDays(3)).isValidDateRange());

        // start equals end
        assertTrue(build(base, base).isValidDateRange());
        assertTrue(build(base, LocalDateTime.of(2024, 5, 10, 12, 0, 0)).isValidDateRange());

        // start after end
        assertFalse(build(base.plusNanos(1), base).isValidDateRange());
        assertFalse(build(base.plusDays(3), base).isValidDateRange());

        // missing bounds are always valid
        assertTrue(build(null, null).isValidDateRange());
        assertTrue(build(base, null).isValidDateRange());
        assertTrue(build(null, base).isValidDateRange());
    }
}
