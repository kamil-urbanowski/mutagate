package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationMutaGate18Test {

    @Test
    void getStrengthReturnsValueSetViaSetter() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertNull(medication.getStrength());

        BigDecimal strength = new BigDecimal("500.000");
        medication.setStrength(strength);

        assertSame(strength, medication.getStrength());
        assertEquals(new BigDecimal("500.000"), medication.getStrength());
    }
}
