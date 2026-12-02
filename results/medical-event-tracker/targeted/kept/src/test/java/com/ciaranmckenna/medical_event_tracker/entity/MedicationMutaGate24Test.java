package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate24Test {

    @Test
    void isActive_reflectsActiveState() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertTrue(medication.isActive());

        medication.setActive(false);
        assertFalse(medication.isActive());

        medication.setActive(true);
        assertTrue(medication.isActive());

        medication.softDelete();
        assertFalse(medication.isActive());
    }
}
