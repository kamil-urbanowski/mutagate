package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate8Test {

    @Test
    void getCreatedAt_returnsValueStoredInField() throws Exception {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        LocalDateTime expected = LocalDateTime.of(2024, 5, 17, 10, 30, 15);

        Field field = Medication.class.getDeclaredField("createdAt");
        field.setAccessible(true);
        field.set(medication, expected);

        assertEquals(expected, medication.getCreatedAt());
    }
}
