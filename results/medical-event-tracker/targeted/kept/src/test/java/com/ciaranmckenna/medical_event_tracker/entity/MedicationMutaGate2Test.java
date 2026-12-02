package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate2Test {

    @Test
    void equals_handlesNullClassAndIdComparison() {
        Medication a = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication b = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);

        // Same class, both ids null -> equal (reaches the id comparison)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Null argument -> not equal
        assertFalse(a.equals(null));

        // Different class -> not equal
        assertFalse(a.equals("Aspirin"));
    }
}
