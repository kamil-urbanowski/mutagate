package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate7Test {

    @Test
    void getName_reflectsConstructorSetterAndNull() {
        Medication defaultMedication = new Medication();
        assertNull(defaultMedication.getName());

        Medication medication = new Medication("Ibuprofen", Medication.MedicationType.TABLET);
        assertEquals("Ibuprofen", medication.getName());

        medication.setName("Amoxicillin");
        assertEquals("Amoxicillin", medication.getName());

        medication.setName(null);
        assertNull(medication.getName());

        Medication otherMedication = new Medication("Aspirin", Medication.MedicationType.CAPSULE);
        otherMedication.setName("  Spaced Name  ");
        assertEquals("  Spaced Name  ", otherMedication.getName());
        assertEquals("Amoxicillin".length() > 0 ? null : "", medication.getName());
    }
}
