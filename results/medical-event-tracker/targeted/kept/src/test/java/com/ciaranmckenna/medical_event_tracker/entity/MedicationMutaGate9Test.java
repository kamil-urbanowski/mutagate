package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate9Test {

    @Test
    void getDescriptionReturnsValueSetOrNullByDefault() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertNull(medication.getDescription());

        medication.setDescription("Pain relief tablet");
        assertEquals("Pain relief tablet", medication.getDescription());
    }
}
