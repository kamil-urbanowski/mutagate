package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate13Test {

    @Test
    void getDescription_reflectsSetterAndIsIndependentOfOtherFields() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        // Default state: no description set
        assertNull(medication.getDescription());

        // Setting other fields must not affect description
        medication.setGenericName("Acetaminophen");
        medication.setManufacturer("Acme Pharma");
        medication.setUnit("mg");
        assertNull(medication.getDescription());

        // Set description and read it back
        medication.setDescription("Pain reliever");
        assertEquals("Pain reliever", medication.getDescription());

        // Other fields are not affected by setting description
        assertEquals("Acetaminophen", medication.getGenericName());
        assertEquals("Acme Pharma", medication.getManufacturer());
        assertEquals("mg", medication.getUnit());

        // Overwrite with a new value
        medication.setDescription("Fever reducer");
        assertEquals("Fever reducer", medication.getDescription());

        // Empty string is preserved as-is (no normalization)
        medication.setDescription("");
        assertEquals("", medication.getDescription());

        // Can be reset to null
        medication.setDescription(null);
        assertNull(medication.getDescription());
    }
}
