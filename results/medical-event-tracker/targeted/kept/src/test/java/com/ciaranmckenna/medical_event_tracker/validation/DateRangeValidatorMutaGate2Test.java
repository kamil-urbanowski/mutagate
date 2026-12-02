package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DateRangeValidatorMutaGate2Test {

    @Test
    void nullSearchRequestIsConsideredValid() {
        DateRangeValidator validator = new DateRangeValidator();

        assertTrue(validator.isValid(null, null));
    }
}
