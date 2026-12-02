package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate2Test {

    @Test
    void constructorAssignsFieldsAndDefaults() {
        Patient patient = new Patient();
        Medication medication = new Medication();
        BigDecimal dosage = new BigDecimal("2.500");
        LocalDateTime start = LocalDateTime.of(2024, 1, 15, 8, 30);

        PatientMedication pm = new PatientMedication(patient, medication, dosage, "mg",
                PatientMedication.Frequency.TWICE_DAILY, start);

        assertSame(patient, pm.getPatient());
        assertSame(medication, pm.getMedication());
        assertSame(dosage, pm.getDosage());
        assertEquals("mg", pm.getDosageUnit());
        assertEquals(PatientMedication.Frequency.TWICE_DAILY, pm.getFrequency());
        assertEquals(start, pm.getStartDate());
        assertTrue(pm.isActive());

        assertNull(pm.getId());
        assertNull(pm.getEndDate());
        assertNull(pm.getMorningTime());
        assertNull(pm.getEveningTime());
        assertNull(pm.getAdditionalTimes());
        assertNull(pm.getInstructions());
        assertNull(pm.getNotes());
        assertNull(pm.getVersion());
    }
}
