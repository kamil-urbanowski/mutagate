package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate4Test {

    @Test
    void equalsReturnsTrueForSameInstance() {
        PatientMedication medication = new PatientMedication();

        assertTrue(medication.equals(medication));
    }
}
