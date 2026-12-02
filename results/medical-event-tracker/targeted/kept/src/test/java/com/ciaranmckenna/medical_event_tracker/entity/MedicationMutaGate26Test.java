package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate26Test {

    @Test
    void toString_includesAllFields() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setStrength(new BigDecimal("500.5"));
        medication.setUnit("mg");

        assertEquals(
                "Medication{id=null, name='Aspirin', type=TABLET, strength=500.5, unit='mg', active=true}",
                medication.toString());
    }
}
