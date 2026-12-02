package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMutaGate15Test {

    @Test
    void getUpdatedAt_returnsValueOfUpdatedAtField() throws Exception {
        Patient patient = new Patient();
        assertNull(patient.getUpdatedAt());

        LocalDateTime timestamp = LocalDateTime.of(2024, 5, 17, 10, 30, 45);
        Field field = Patient.class.getDeclaredField("updatedAt");
        field.setAccessible(true);
        field.set(patient, timestamp);

        assertEquals(timestamp, patient.getUpdatedAt());
    }
}
