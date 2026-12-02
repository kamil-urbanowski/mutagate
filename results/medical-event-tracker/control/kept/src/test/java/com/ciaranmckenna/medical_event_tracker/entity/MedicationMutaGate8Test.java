package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate8Test {

    @Test
    void getGenericName_reflectsDefaultAndSetterChanges() {
        Medication medication = new Medication("Panadol", Medication.MedicationType.TABLET);

        // Default: not set by either constructor
        assertNull(medication.getGenericName());

        medication.setGenericName("Paracetamol");
        assertEquals("Paracetamol", medication.getGenericName());

        // Independent of other fields
        medication.setName("Other");
        medication.setManufacturer("Acme");
        assertEquals("Paracetamol", medication.getGenericName());

        // Overwrite
        medication.setGenericName("Acetaminophen");
        assertEquals("Acetaminophen", medication.getGenericName());

        // Can be reset to null
        medication.setGenericName(null);
        assertNull(medication.getGenericName());

        // Default constructor also yields null
        assertNull(new Medication().getGenericName());
    }
}
