package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class AuthenticationHelperMutaGate28Test {

    @Test
    void ownsPatientReturnsFalseForNullPatient() {
        AuthenticationHelper helper = new AuthenticationHelper(null);

        assertFalse(helper.ownsPatient(null));
    }
}
