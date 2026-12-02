package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate15Test {

    @Test
    void getManufacturerReturnsValueSetOrNull() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertNull(medication.getManufacturer());

        medication.setManufacturer("Acme Pharma");
        assertEquals("Acme Pharma", medication.getManufacturer());
    }
}
