package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate38Test {

    @Test
    void softDeleteDeactivatesWithoutChangingEndDateOrOtherFieldsAndIsIdempotent() {
        LocalDateTime start = LocalDateTime.now().minusDays(5);
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("2.500"), "mg",
                PatientMedication.Frequency.TWICE_DAILY, start);
        LocalDateTime end = LocalDateTime.now().plusDays(10);
        pm.setEndDate(end);
        pm.setNotes("some notes");

        assertTrue(pm.isActive());
        assertTrue(pm.isCurrentlyActive());

        pm.softDelete();

        assertFalse(pm.isActive());
        assertFalse(pm.isCurrentlyActive());
        assertEquals(end, pm.getEndDate());
        assertEquals(start, pm.getStartDate());
        assertEquals(new BigDecimal("2.500"), pm.getDosage());
        assertEquals("mg", pm.getDosageUnit());
        assertEquals(PatientMedication.Frequency.TWICE_DAILY, pm.getFrequency());
        assertEquals("some notes", pm.getNotes());

        pm.softDelete();
        assertFalse(pm.isActive());
        assertEquals(end, pm.getEndDate());

        PatientMedication noEnd = new PatientMedication(null, null, BigDecimal.ONE, "ml",
                PatientMedication.Frequency.ONCE_DAILY, start);
        noEnd.softDelete();
        assertFalse(noEnd.isActive());
        assertNull(noEnd.getEndDate());
    }
}
