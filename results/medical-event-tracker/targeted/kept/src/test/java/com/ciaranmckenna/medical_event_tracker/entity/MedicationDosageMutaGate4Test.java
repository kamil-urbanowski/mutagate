package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageMutaGate4Test {

    @Test
    void getUpdatedAt_returnsValueSetViaSetter() {
        MedicationDosage dosage = new MedicationDosage();
        assertNull(dosage.getUpdatedAt());

        LocalDateTime updated = LocalDateTime.of(2024, 5, 17, 10, 30, 15);
        dosage.setUpdatedAt(updated);

        assertSame(updated, dosage.getUpdatedAt());
        assertEquals(updated, dosage.getUpdatedAt());
    }
}
