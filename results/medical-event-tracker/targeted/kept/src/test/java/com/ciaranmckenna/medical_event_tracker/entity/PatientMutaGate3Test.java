package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate3Test {

    @Test
    void equals_handlesNullDifferentClassAndSameClass() {
        Patient first = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);
        Patient second = new Patient("Jane", "Smith", LocalDate.of(1985, 6, 15), Patient.Gender.FEMALE, null);

        // Same class, both ids null: equal (fails if the class check is negated)
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));

        // Null argument: false without exception (fails if the null check is negated)
        assertFalse(first.equals(null));

        // Different class: false
        assertFalse(first.equals("not a patient"));
        assertFalse(first.equals(new Object()));

        // Reflexive
        assertTrue(first.equals(first));
    }
}
