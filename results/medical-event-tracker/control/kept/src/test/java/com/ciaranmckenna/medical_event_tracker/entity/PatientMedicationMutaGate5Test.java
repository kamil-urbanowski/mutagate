package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate5Test {

    @Test
    void discontinueDeactivatesAndSetsEndDateToNowWithoutChangingOtherFields() {
        LocalDateTime start = LocalDateTime.now().minusDays(10);
        LocalDateTime originalEnd = LocalDateTime.now().plusDays(30);
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("5.000"),
                "mg", PatientMedication.Frequency.TWICE_DAILY, start);
        pm.setEndDate(originalEnd);
        pm.setNotes("keep");

        assertTrue(pm.isActive());

        LocalDateTime before = LocalDateTime.now();
        pm.discontinue();
        LocalDateTime after = LocalDateTime.now();

        assertFalse(pm.isActive());
        assertNotNull(pm.getEndDate());
        assertFalse(pm.getEndDate().isBefore(before));
        assertFalse(pm.getEndDate().isAfter(after));
        assertTrue(pm.getEndDate().isBefore(originalEnd));

        assertEquals(start, pm.getStartDate());
        assertEquals(new BigDecimal("5.000"), pm.getDosage());
        assertEquals("mg", pm.getDosageUnit());
        assertSame(PatientMedication.Frequency.TWICE_DAILY, pm.getFrequency());
        assertEquals("keep", pm.getNotes());

        assertFalse(pm.isCurrentlyActive());
    }
}
