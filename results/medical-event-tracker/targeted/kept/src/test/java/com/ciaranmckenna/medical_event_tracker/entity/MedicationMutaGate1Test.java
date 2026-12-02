package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate1Test {

    @Test
    @SuppressWarnings({"EqualsWithItself", "ConstantConditions"})
    void equals_returnsTrueForSameInstance_andFalseForNullOrOtherType() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        assertTrue(medication.equals(medication));
        assertFalse(medication.equals(null));
        assertFalse(medication.equals("Aspirin"));
        assertEquals(medication.hashCode(), medication.hashCode());
    }
}
