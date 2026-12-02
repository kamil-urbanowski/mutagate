package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageMutaGate2Test {

    @Test
    void getCreatedAt_returnsValueSetViaSetter() {
        MedicationDosage dosage = new MedicationDosage();
        assertNull(dosage.getCreatedAt());

        LocalDateTime createdAt = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
        dosage.setCreatedAt(createdAt);

        assertSame(createdAt, dosage.getCreatedAt());
        assertEquals(createdAt, dosage.getCreatedAt());
    }
}
