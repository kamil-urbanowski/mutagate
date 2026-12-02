package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate2Test {

    @Test
    void passwordWithExactlyMinimumLengthIsValid() {
        PasswordValidator validator = new PasswordValidator();

        // Exactly 8 characters, with uppercase, lowercase, digit and special character.
        // The context is never used on the valid path.
        assertTrue(validator.isValid("Abcdef1!", null));
    }
}
