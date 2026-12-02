package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationMutaGate10Test {

    @Test
    void getStrength_returnsNullByDefault_andReflectsSetterValueUnchanged() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        assertNull(medication.getStrength());

        BigDecimal first = new BigDecimal("500.000");
        medication.setStrength(first);
        assertSame(first, medication.getStrength());
        assertEquals("500.000", medication.getStrength().toPlainString());
        assertEquals(3, medication.getStrength().scale());

        BigDecimal second = new BigDecimal("0.250");
        medication.setStrength(second);
        assertSame(second, medication.getStrength());
        assertEquals(0, new BigDecimal("0.25").compareTo(medication.getStrength()));

        medication.setStrength(null);
        assertNull(medication.getStrength());
    }
}
