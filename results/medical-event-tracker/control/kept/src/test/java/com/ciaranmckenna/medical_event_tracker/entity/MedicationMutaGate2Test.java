package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate2Test {

    @Test
    void getFullName_appendsStrengthAndUnitOnlyWhenBothPresent() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        // Neither strength nor unit set
        assertEquals("Paracetamol", medication.getFullName());

        // Only strength set
        medication.setStrength(new BigDecimal("500"));
        assertEquals("Paracetamol", medication.getFullName());

        // Both set: single space between name and strength, no space before unit
        medication.setUnit("mg");
        assertEquals("Paracetamol 500mg", medication.getFullName());

        // BigDecimal is rendered via toString, preserving scale
        medication.setStrength(new BigDecimal("2.500"));
        assertEquals("Paracetamol 2.500mg", medication.getFullName());

        // Only unit set (strength cleared)
        medication.setStrength(null);
        assertEquals("Paracetamol", medication.getFullName());
    }
}
