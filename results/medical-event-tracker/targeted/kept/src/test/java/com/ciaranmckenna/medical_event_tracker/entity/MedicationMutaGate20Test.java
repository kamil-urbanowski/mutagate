package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate20Test {

    @Test
    void getUnit_returnsValueSetViaSetter() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertNull(medication.getUnit());

        medication.setUnit("mg");

        assertEquals("mg", medication.getUnit());
    }
}
