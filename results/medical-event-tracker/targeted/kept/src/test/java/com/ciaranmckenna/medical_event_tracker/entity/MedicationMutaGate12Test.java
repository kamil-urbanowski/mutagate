package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate12Test {

    @Test
    void getFullName_includesNameStrengthAndUnit() {
        Medication withStrength = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        withStrength.setStrength(new BigDecimal("500"));
        withStrength.setUnit("mg");

        Medication nameOnly = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);

        assertEquals("Paracetamol 500mg", withStrength.getFullName());
        assertEquals("Ibuprofen", nameOnly.getFullName());
    }
}
