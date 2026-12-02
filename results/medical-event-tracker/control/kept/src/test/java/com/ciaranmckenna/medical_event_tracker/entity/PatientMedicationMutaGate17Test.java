package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate17Test {

    @Test
    void getEndDateReflectsSetterAndDiscontinue() {
        LocalDateTime start = LocalDateTime.of(2020, 1, 1, 8, 0);
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("1.5"),
                "mg", PatientMedication.Frequency.ONCE_DAILY, start);

        // Default is null after construction
        assertNull(pm.getEndDate());

        // Setter value is returned as-is
        LocalDateTime end = LocalDateTime.of(2030, 6, 15, 12, 30);
        pm.setEndDate(end);
        assertSame(end, pm.getEndDate());
        assertEquals(end, pm.getEndDate());

        // Setting null clears it
        pm.setEndDate(null);
        assertNull(pm.getEndDate());

        // discontinue() sets end date to approximately now
        LocalDateTime before = LocalDateTime.now();
        pm.discontinue();
        LocalDateTime after = LocalDateTime.now();

        LocalDateTime result = pm.getEndDate();
        assertNotNull(result);
        assertFalse(result.isBefore(before));
        assertFalse(result.isAfter(after));
        assertFalse(pm.isActive());

        // Setting a new value overrides the discontinue value
        pm.setEndDate(end);
        assertEquals(end, pm.getEndDate());

        // softDelete does not alter end date
        pm.softDelete();
        assertTrue(end.equals(pm.getEndDate()));
    }
}
