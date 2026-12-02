package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMutaGate17Test {

    @Test
    void getCreatedAt_isNullUntilPersistedAndReturnsStoredTimestamp() throws Exception {
        Patient defaultPatient = new Patient();
        assertNull(defaultPatient.getCreatedAt());

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1),
                Patient.Gender.MALE, new User());
        assertNull(patient.getCreatedAt());

        LocalDateTime timestamp = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
        Field field = Patient.class.getDeclaredField("createdAt");
        field.setAccessible(true);
        field.set(patient, timestamp);

        assertSame(timestamp, patient.getCreatedAt());
        assertNull(defaultPatient.getCreatedAt());
    }
}
