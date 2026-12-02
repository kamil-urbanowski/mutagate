package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate6Test {

    @Test
    void equals_returnsFalseForNullAndDifferentClass_trueForSameInstance() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);

        assertTrue(patient.equals(patient));
        assertFalse(patient.equals(null));
        assertFalse(patient.equals("not a patient"));
    }
}
