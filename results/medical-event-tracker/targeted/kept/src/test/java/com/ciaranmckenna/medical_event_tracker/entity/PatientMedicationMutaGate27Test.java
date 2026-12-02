package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate27Test {

    @Test
    void isActiveReflectsActiveFlag() {
        PatientMedication pm = new PatientMedication();
        assertTrue(pm.isActive());

        pm.setActive(false);
        assertFalse(pm.isActive());

        pm.setActive(true);
        assertTrue(pm.isActive());
    }
}
