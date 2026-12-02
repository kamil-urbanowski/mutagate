package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate11Test {

    @Test
    void getUnit_reflectsSetUnitAndIsIndependentOfOtherFields() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        // Default is null before any unit is set
        assertNull(medication.getUnit());

        // Setting other fields must not affect unit
        medication.setStrength(new BigDecimal("500"));
        medication.setManufacturer("Acme");
        medication.setGenericName("Acetaminophen");
        assertNull(medication.getUnit());

        // Returns exactly what was set
        medication.setUnit("mg");
        assertEquals("mg", medication.getUnit());

        // Reflects updates
        medication.setUnit("ml");
        assertEquals("ml", medication.getUnit());

        // Other fields don't overwrite it
        medication.setManufacturer("Other");
        medication.setDescription("desc");
        assertEquals("ml", medication.getUnit());

        // Can be reset to null
        medication.setUnit(null);
        assertNull(medication.getUnit());
    }
}
