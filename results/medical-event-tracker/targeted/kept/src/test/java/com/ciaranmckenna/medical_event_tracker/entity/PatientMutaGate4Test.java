package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate4Test {

    @Test
    void equals_sameInstance_returnsTrue() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, new User());

        assertTrue(patient.equals(patient));
    }
}
