package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationMutaGate17Test {

    @Test
    void getUpdatedAt_returnsNullInitiallyAndReflectsFieldValue() throws Exception {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        // No setter exists and no persistence has occurred, so it is null by default
        assertNull(medication.getUpdatedAt());

        Field field = Medication.class.getDeclaredField("updatedAt");
        field.setAccessible(true);

        LocalDateTime first = LocalDateTime.of(2024, 5, 17, 10, 30, 15);
        field.set(medication, first);
        assertSame(first, medication.getUpdatedAt());
        assertEquals(first, medication.getUpdatedAt());

        LocalDateTime second = first.plusDays(3);
        field.set(medication, second);
        assertEquals(second, medication.getUpdatedAt());

        // Other timestamp getter is independent
        assertNull(medication.getCreatedAt());
    }
}
