package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate21Test {

    @Test
    void setType_replacesExistingTypeAndAllowsNull_withoutAffectingOtherFields() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        assertEquals(Medication.MedicationType.TABLET, medication.getType());

        for (Medication.MedicationType type : Medication.MedicationType.values()) {
            medication.setType(type);
            assertEquals(type, medication.getType());
        }

        medication.setType(Medication.MedicationType.LIQUID);
        assertEquals(Medication.MedicationType.LIQUID, medication.getType());
        assertEquals("Aspirin", medication.getName());
        assertEquals(true, medication.isActive());

        medication.setType(null);
        assertNull(medication.getType());
        assertEquals("Aspirin", medication.getName());
        assertEquals(true, medication.isActive());
    }
}
