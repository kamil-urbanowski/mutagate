package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SanitizedInputValidatorMutaGate8Test {

    @Test
    void nullEmptyAndBlankInputsAreValid() {
        SanitizedInputValidator validator = new SanitizedInputValidator();

        // The sanitizer is never injected; these inputs must return before it is used.
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("", null));
        assertTrue(validator.isValid("   \t\n ", null));
    }
}
