package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate23Test {

    @Test
    void setUnit_updatesUnitAndAffectsFullName() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertNull(medication.getUnit());

        // Unit alone does not appear in full name without strength
        medication.setUnit("mg");
        assertEquals("mg", medication.getUnit());
        assertEquals("Paracetamol", medication.getFullName());

        // With strength, unit is appended
        medication.setStrength(new BigDecimal("500"));
        assertEquals("Paracetamol 500mg", medication.getFullName());

        // Overwriting replaces the previous value
        medication.setUnit("ml");
        assertEquals("ml", medication.getUnit());
        assertEquals("Paracetamol 500ml", medication.getFullName());

        // Setting null clears the unit and removes it from full name
        medication.setUnit(null);
        assertNull(medication.getUnit());
        assertEquals("Paracetamol", medication.getFullName());

        // Empty string is stored as-is (no normalization)
        medication.setUnit("");
        assertEquals("", medication.getUnit());
        assertEquals("Paracetamol 500", medication.getFullName());
    }
}
