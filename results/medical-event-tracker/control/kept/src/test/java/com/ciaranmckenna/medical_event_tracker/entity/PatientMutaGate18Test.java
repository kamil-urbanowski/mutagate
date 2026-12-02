package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMutaGate18Test {

    @Test
    void getUpdatedAt_isNullUntilPopulated_thenReturnsStoredValue() throws Exception {
        Patient defaultPatient = new Patient();
        assertNull(defaultPatient.getUpdatedAt());

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);
        assertNull(patient.getUpdatedAt());

        Field updatedAtField = Patient.class.getDeclaredField("updatedAt");
        updatedAtField.setAccessible(true);

        LocalDateTime first = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
        updatedAtField.set(patient, first);
        assertSame(first, patient.getUpdatedAt());
        assertEquals(first, patient.getUpdatedAt());

        LocalDateTime second = LocalDateTime.of(2025, 7, 1, 8, 0, 0);
        updatedAtField.set(patient, second);
        assertSame(second, patient.getUpdatedAt());

        // other instances remain unaffected
        assertNull(defaultPatient.getUpdatedAt());
        assertNull(patient.getCreatedAt());
    }
}
