package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate20Test {

    @Test
    void isActiveReflectsDefaultAndStateChanges() {
        PatientMedication defaultConstructed = new PatientMedication();
        assertTrue(defaultConstructed.isActive());

        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));
        assertTrue(pm.isActive());

        pm.setActive(false);
        assertFalse(pm.isActive());

        pm.setActive(true);
        assertTrue(pm.isActive());

        pm.softDelete();
        assertFalse(pm.isActive());

        pm.setActive(true);
        assertTrue(pm.isActive());

        pm.discontinue();
        assertFalse(pm.isActive());
    }
}
