package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate9Test {

    @Test
    void getType_reflectsConstructorAndSetterValues() {
        Medication defaultMedication = new Medication();
        assertNull(defaultMedication.getType());

        Medication medication = new Medication("Ventolin", Medication.MedicationType.INHALER);
        assertEquals(Medication.MedicationType.INHALER, medication.getType());

        medication.setType(Medication.MedicationType.PATCH);
        assertEquals(Medication.MedicationType.PATCH, medication.getType());

        medication.setType(null);
        assertNull(medication.getType());

        for (Medication.MedicationType type : Medication.MedicationType.values()) {
            medication.setType(type);
            assertEquals(type, medication.getType());
        }
    }
}
