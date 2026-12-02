package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate3Test {

    @Test
    void equalsHandlesDistinctInstancesNullAndOtherTypes() {
        PatientMedication first = new PatientMedication();
        PatientMedication second = new PatientMedication();

        // Distinct instances of the same class with the same (null) id are equal
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));

        // Null is never equal
        assertFalse(first.equals(null));

        // A different class is never equal
        assertFalse(first.equals("not a patient medication"));
    }
}
