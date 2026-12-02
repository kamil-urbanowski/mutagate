package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate8Test {

    @Test
    void nullAndBlankPasswordsAreInvalid() {
        PasswordValidator validator = new PasswordValidator();

        assertFalse(validator.isValid(null, null));
        assertFalse(validator.isValid("", null));
        assertFalse(validator.isValid("   ", null));
    }
}
