package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate16Test {

    private MedicationDosageSearchRequest build(LocalDateTime start, LocalDateTime end) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, start, end, null, null, null, null);
    }

    @Test
    void isValidDateRangeHandlesBeforeEqualAfterAndMissingDates() {
        LocalDateTime earlier = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime later = LocalDateTime.of(2024, 1, 2, 8, 0);

        assertTrue(build(earlier, later).isValidDateRange(), "start before end should be valid");
        assertTrue(build(earlier, earlier).isValidDateRange(), "start equal to end should be valid");
        assertFalse(build(later, earlier).isValidDateRange(), "start after end should be invalid");
        assertTrue(build(null, earlier).isValidDateRange(), "missing start should be valid");
        assertTrue(build(earlier, null).isValidDateRange(), "missing end should be valid");
    }
}
