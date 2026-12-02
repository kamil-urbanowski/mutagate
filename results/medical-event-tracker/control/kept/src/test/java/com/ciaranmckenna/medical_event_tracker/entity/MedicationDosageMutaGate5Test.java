package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageMutaGate5Test {

    @Test
    void onCreate_setsCreatedAtAndUpdatedAtToCurrentTimeAndLeavesOtherFieldsUntouched() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.now().minusHours(1);
        MedicationDosage dosage = new MedicationDosage(
                patientId, medicationId, administrationTime,
                new BigDecimal("10.5"), "mg", DosageSchedule.AM, true, "note");

        LocalDateTime before = LocalDateTime.now();
        dosage.onCreate();
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(dosage.getCreatedAt());
        assertNotNull(dosage.getUpdatedAt());
        assertFalse(dosage.getCreatedAt().isBefore(before));
        assertFalse(dosage.getCreatedAt().isAfter(after));
        assertFalse(dosage.getUpdatedAt().isBefore(before));
        assertFalse(dosage.getUpdatedAt().isAfter(after));
        assertFalse(dosage.getUpdatedAt().isBefore(dosage.getCreatedAt().minusSeconds(1)));
        assertTrue(Math.abs(java.time.Duration.between(dosage.getCreatedAt(), dosage.getUpdatedAt()).toSeconds()) < 1);

        assertEquals(patientId, dosage.getPatientId());
        assertEquals(medicationId, dosage.getMedicationId());
        assertEquals(administrationTime, dosage.getAdministrationTime());
        assertEquals(0, new BigDecimal("10.5").compareTo(dosage.getDosageAmount()));
        assertEquals("mg", dosage.getDosageUnit());
        assertEquals(DosageSchedule.AM, dosage.getSchedule());
        assertTrue(dosage.isAdministered());
        assertEquals("note", dosage.getNotes());
    }
}
