package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate1Test {

    @Test
    void equals_identityAndNonIdentityBehaviour() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);

        // Same instance is equal to itself
        assertTrue(patient.equals(patient));

        // A different instance is never reached via the identity shortcut
        assertFalse(patient.equals(null));
        assertFalse(patient.equals(new Object()));
        assertFalse(patient.equals("John Doe"));

        // Two instances with no IDs compare by ID (both null), so they are equal
        Patient other = new Patient("Jane", "Smith", LocalDate.of(1985, 6, 15), Patient.Gender.FEMALE, null);
        assertTrue(patient.equals(other));
        assertEquals(patient.hashCode(), other.hashCode());
    }
}
