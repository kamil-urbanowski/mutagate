package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate1Test {

    @Test
    void equalsHandlesSameInstanceNullAndOtherTypes() {
        PatientMedication medication = new PatientMedication();

        assertTrue(medication.equals(medication));
        assertFalse(medication.equals(null));
        assertFalse(medication.equals("not a patient medication"));
        assertEquals(medication.hashCode(), medication.hashCode());
    }
}
