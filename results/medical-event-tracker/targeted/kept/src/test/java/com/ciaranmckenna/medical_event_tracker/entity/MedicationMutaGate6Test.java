package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate6Test {

    @Test
    void equalsReturnsFalseForNullAndDifferentClass() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        assertFalse(medication.equals(null));
        assertFalse(medication.equals("Aspirin"));
        assertFalse(medication.equals(new Object()));
        assertTrue(medication.equals(medication));
    }
}
