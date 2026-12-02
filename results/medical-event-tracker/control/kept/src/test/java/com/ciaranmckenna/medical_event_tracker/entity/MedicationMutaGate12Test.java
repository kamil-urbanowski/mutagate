package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate12Test {

    @Test
    void getManufacturer_reflectsDefaultSetAndOverwriteWithoutAffectingOtherFields() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        // Default is null
        assertNull(medication.getManufacturer());

        medication.setManufacturer("Acme Pharma");
        assertEquals("Acme Pharma", medication.getManufacturer());

        // Other fields are not affected and do not leak into manufacturer
        medication.setGenericName("Acetaminophen");
        medication.setDescription("Pain relief");
        medication.setUnit("mg");
        assertEquals("Acme Pharma", medication.getManufacturer());

        // Overwrite
        medication.setManufacturer("Beta Labs");
        assertEquals("Beta Labs", medication.getManufacturer());

        // Empty string is preserved as-is
        medication.setManufacturer("");
        assertEquals("", medication.getManufacturer());

        // Reset to null
        medication.setManufacturer(null);
        assertNull(medication.getManufacturer());
    }
}
