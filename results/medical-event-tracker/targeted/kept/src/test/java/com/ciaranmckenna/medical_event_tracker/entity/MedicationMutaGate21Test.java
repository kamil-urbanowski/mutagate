package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationMutaGate21Test {

    @Test
    void getUpdatedAt_returnsValueOfUpdatedAtField() throws Exception {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        assertNull(medication.getUpdatedAt());

        LocalDateTime timestamp = LocalDateTime.of(2024, 5, 17, 10, 30, 45);
        Field field = Medication.class.getDeclaredField("updatedAt");
        field.setAccessible(true);
        field.set(medication, timestamp);

        assertSame(timestamp, medication.getUpdatedAt());
        assertEquals(timestamp, medication.getUpdatedAt());
    }
}
