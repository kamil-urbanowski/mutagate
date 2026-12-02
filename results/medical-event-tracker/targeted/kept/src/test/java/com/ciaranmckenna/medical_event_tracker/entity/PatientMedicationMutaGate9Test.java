package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate9Test {

    @Test
    void getCreatedAtReturnsTheStoredTimestamp() throws Exception {
        PatientMedication medication = new PatientMedication();
        assertNull(medication.getCreatedAt());

        LocalDateTime expected = LocalDateTime.of(2024, 5, 17, 10, 30, 15);
        Field field = PatientMedication.class.getDeclaredField("createdAt");
        field.setAccessible(true);
        field.set(medication, expected);

        LocalDateTime actual = medication.getCreatedAt();

        assertSame(expected, actual);
        assertEquals(expected, actual);
    }
}
