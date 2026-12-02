package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventSearchRequest;
import org.junit.jupiter.api.Test;

class DateRangeValidatorMutaGate2Test {

    @Test
    void initializeAcceptsAnnotationAndNullWithoutThrowingAndLeavesValidatorUsable() {
        ValidDateRange annotation = MedicalEventSearchRequest.class.getAnnotation(ValidDateRange.class);
        assertNotNull(annotation);

        DateRangeValidator validator = new DateRangeValidator();

        assertDoesNotThrow(() -> validator.initialize(annotation));
        assertTrue(validator.isValid(null, null));

        assertDoesNotThrow(() -> validator.initialize(null));
        assertTrue(validator.isValid(null, null));
    }
}
