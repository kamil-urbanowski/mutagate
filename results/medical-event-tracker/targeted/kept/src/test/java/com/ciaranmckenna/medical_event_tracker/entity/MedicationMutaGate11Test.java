package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate11Test {

    @Test
    void getFullName_appendsStrengthAndUnitOnlyWhenBothArePresent() {
        Medication both = new Medication("Aspirin", Medication.MedicationType.TABLET);
        both.setStrength(new BigDecimal("500"));
        both.setUnit("mg");
        assertEquals("Aspirin 500mg", both.getFullName());

        Medication strengthOnly = new Medication("Aspirin", Medication.MedicationType.TABLET);
        strengthOnly.setStrength(new BigDecimal("500"));
        assertEquals("Aspirin", strengthOnly.getFullName());

        Medication unitOnly = new Medication("Aspirin", Medication.MedicationType.TABLET);
        unitOnly.setUnit("mg");
        assertEquals("Aspirin", unitOnly.getFullName());

        Medication neither = new Medication("Aspirin", Medication.MedicationType.TABLET);
        assertEquals("Aspirin", neither.getFullName());
    }
}
