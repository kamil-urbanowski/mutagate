package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate10Test {

    @Test
    void getFullName_appendsStrengthAndUnitOnlyWhenBothPresent() {
        Medication both = new Medication("Aspirin", Medication.MedicationType.TABLET);
        both.setStrength(new BigDecimal("500.5"));
        both.setUnit("mg");
        assertEquals("Aspirin 500.5mg", both.getFullName());

        Medication noStrength = new Medication("Aspirin", Medication.MedicationType.TABLET);
        noStrength.setUnit("mg");
        assertEquals("Aspirin", noStrength.getFullName());

        Medication noUnit = new Medication("Aspirin", Medication.MedicationType.TABLET);
        noUnit.setStrength(new BigDecimal("500.5"));
        assertEquals("Aspirin", noUnit.getFullName());

        Medication neither = new Medication("Aspirin", Medication.MedicationType.TABLET);
        assertEquals("Aspirin", neither.getFullName());
    }
}
