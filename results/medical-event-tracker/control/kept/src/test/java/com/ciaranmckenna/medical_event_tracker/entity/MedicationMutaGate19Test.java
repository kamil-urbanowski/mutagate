package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate19Test {

    @Test
    void setName_replacesNameAndAffectsFullNameAndToString_andAcceptsNull() {
        Medication medication = new Medication("Original", Medication.MedicationType.TABLET);
        assertEquals("Original", medication.getName());

        String newName = "Ibuprofen";
        medication.setName(newName);

        assertSame(newName, medication.getName());
        assertEquals("Ibuprofen", medication.getFullName());
        assertTrue(medication.toString().contains("name='Ibuprofen'"));

        // other fields untouched
        assertEquals(Medication.MedicationType.TABLET, medication.getType());
        assertTrue(medication.isActive());

        // overwrite again
        medication.setName("Aspirin");
        assertEquals("Aspirin", medication.getName());
        assertEquals("Aspirin", medication.getFullName());

        // no validation in setter: null and blank are stored as-is
        medication.setName("");
        assertEquals("", medication.getName());

        medication.setName(null);
        assertNull(medication.getName());
        assertTrue(medication.toString().contains("name='null'"));
    }
}
