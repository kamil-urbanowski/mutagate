package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate23Test {

    @Test
    void getUpdatedAtReturnsStoredValue() throws Exception {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getUpdatedAt());

        LocalDateTime expected = LocalDateTime.of(2024, 5, 17, 10, 30, 45);
        Field field = PatientMedication.class.getDeclaredField("updatedAt");
        field.setAccessible(true);
        field.set(pm, expected);

        assertSame(expected, pm.getUpdatedAt());
    }
}
