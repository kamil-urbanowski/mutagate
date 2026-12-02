package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate26Test {

    @Test
    void setActive_togglesActiveFlagAndIsIdempotent() {
        Medication medication = new Medication("Ibuprofen", Medication.MedicationType.TABLET);
        assertTrue(medication.isActive());

        medication.setActive(false);
        assertFalse(medication.isActive());

        medication.setActive(false);
        assertFalse(medication.isActive());

        medication.setActive(true);
        assertTrue(medication.isActive());

        medication.setActive(true);
        assertTrue(medication.isActive());

        medication.setActive(false);
        medication.softDelete();
        assertFalse(medication.isActive());

        medication.setActive(true);
        assertTrue(medication.isActive());
    }
}
