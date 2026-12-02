package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationMutaGate16Test {

    @Test
    void getCreatedAt_returnsNullForNewMedicationAndReflectsStoredFieldValue() throws Exception {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        // No setter and no persistence: createdAt is unset on a fresh instance
        assertNull(medication.getCreatedAt());

        Field createdAtField = Medication.class.getDeclaredField("createdAt");
        createdAtField.setAccessible(true);

        LocalDateTime created = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
        createdAtField.set(medication, created);

        assertSame(created, medication.getCreatedAt());
        assertEquals(created, medication.getCreatedAt());

        // Must not be confused with updatedAt
        assertNull(medication.getUpdatedAt());

        LocalDateTime later = created.plusDays(2);
        createdAtField.set(medication, later);
        assertEquals(later, medication.getCreatedAt());
    }
}
