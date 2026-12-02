package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MedicationMutaGate22Test {

    @Test
    void setStrength_storesValueAffectsFullNameAndAllowsNullReset() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertNull(medication.getStrength());

        BigDecimal strength = new BigDecimal("500.250");
        medication.setStrength(strength);
        assertSame(strength, medication.getStrength());

        // Strength alone (no unit) does not appear in full name
        assertEquals("Paracetamol", medication.getFullName());

        medication.setUnit("mg");
        assertEquals("Paracetamol 500.250mg", medication.getFullName());

        // Overwrite with a different value
        medication.setStrength(new BigDecimal("1.5"));
        assertEquals(new BigDecimal("1.5"), medication.getStrength());
        assertEquals("Paracetamol 1.5mg", medication.getFullName());

        // Reset to null
        medication.setStrength(null);
        assertNull(medication.getStrength());
        assertEquals("Paracetamol", medication.getFullName());

        // Other fields untouched
        assertEquals("mg", medication.getUnit());
        assertEquals("Paracetamol", medication.getName());
        assertEquals(Medication.MedicationType.TABLET, medication.getType());
        assertTrue(medication.isActive());
    }
}
