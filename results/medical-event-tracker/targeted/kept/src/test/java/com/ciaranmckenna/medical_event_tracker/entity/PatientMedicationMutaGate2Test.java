package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate2Test {

    @Test
    void equalsHandlesSameClassNullAndDifferentClass() {
        PatientMedication a = new PatientMedication();
        PatientMedication b = new PatientMedication();

        // Distinct instances of the same class with equal (null) ids are equal
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Null is never equal
        assertFalse(a.equals(null));

        // A different class is never equal
        assertFalse(a.equals("not a patient medication"));
    }
}
