package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate1Test {

    @Test
    void toStringContainsAllFieldsInExpectedFormat() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setStrength(new BigDecimal("500.5"));
        medication.setUnit("mg");

        assertEquals(
                "Medication{id=null, name='Aspirin', type=TABLET, strength=500.5, unit='mg', active=true}",
                medication.toString());

        Medication other = new Medication();
        other.setActive(false);

        assertEquals(
                "Medication{id=null, name='null', type=null, strength=null, unit='null', active=false}",
                other.toString());
    }
}
