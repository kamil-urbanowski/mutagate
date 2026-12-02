package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate4Test {

    @Test
    void equals_returnsTrueForSameInstance() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        assertTrue(medication.equals(medication));
    }
}
