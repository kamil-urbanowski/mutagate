package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate36Test {

    @Test
    void setActiveTogglesFlagAndAffectsCurrentlyActiveWithoutTouchingOtherState() {
        LocalDateTime start = LocalDateTime.now().minusDays(2);
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, start);

        assertTrue(pm.isActive());
        assertTrue(pm.isCurrentlyActive());

        pm.setActive(false);
        assertFalse(pm.isActive());
        assertFalse(pm.isCurrentlyActive());
        assertNull(pm.getEndDate());
        assertEquals(start, pm.getStartDate());
        assertEquals(new BigDecimal("5.000"), pm.getDosage());

        pm.setActive(true);
        assertTrue(pm.isActive());
        assertTrue(pm.isCurrentlyActive());

        pm.setActive(true);
        assertTrue(pm.isActive());

        pm.setActive(false);
        pm.setActive(false);
        assertFalse(pm.isActive());
    }
}
