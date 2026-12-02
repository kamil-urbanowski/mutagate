package com.ciaranmckenna.medical_event_tracker.validation;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventSearchRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DateRangeValidatorMutaGate1Test {

    private static MedicalEventSearchRequest request(LocalDateTime start, LocalDateTime end) {
        return new MedicalEventSearchRequest(
                null, null, null, null, null, start, end, null, null, null, null);
    }

    @Test
    void isValidHandlesNullsAndDateOrdering() {
        DateRangeValidator validator = new DateRangeValidator();
        LocalDateTime earlier = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
        LocalDateTime later = LocalDateTime.of(2024, 1, 1, 10, 0, 1);

        assertTrue(validator.isValid(null, null), "null request is valid");
        assertTrue(validator.isValid(request(null, null), null), "both dates null is valid");
        assertTrue(validator.isValid(request(earlier, null), null), "null end date is valid");
        assertTrue(validator.isValid(request(null, earlier), null), "null start date is valid");
        assertTrue(validator.isValid(request(null, later), null), "null start date with later end is valid");

        assertTrue(validator.isValid(request(earlier, later), null), "start before end is valid");
        assertTrue(validator.isValid(request(earlier, earlier), null), "start equal to end is valid");
        assertTrue(validator.isValid(request(earlier, LocalDateTime.of(2024, 1, 1, 10, 0, 0)), null),
                "equal but distinct instances is valid");

        assertFalse(validator.isValid(request(later, earlier), null), "start after end by one second is invalid");
        assertFalse(validator.isValid(request(LocalDateTime.of(2025, 1, 1, 0, 0), earlier), null),
                "start years after end is invalid");
    }
}
