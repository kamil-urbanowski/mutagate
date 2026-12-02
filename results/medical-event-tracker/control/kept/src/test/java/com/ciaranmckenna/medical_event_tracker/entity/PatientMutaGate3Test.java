package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMutaGate3Test {

    @Test
    void getBmiIfAvailable_handlesMissingInvalidAndRoundedValues() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);

        // Both missing
        assertNull(patient.getBmiIfAvailable());

        // Weight missing
        patient.setHeightCm(new BigDecimal("175"));
        assertNull(patient.getBmiIfAvailable());

        // Height missing
        patient.setHeightCm(null);
        patient.setWeightKg(new BigDecimal("70"));
        assertNull(patient.getBmiIfAvailable());

        // Zero height
        patient.setHeightCm(BigDecimal.ZERO);
        assertNull(patient.getBmiIfAvailable());

        // Negative height
        patient.setHeightCm(new BigDecimal("-175"));
        assertNull(patient.getBmiIfAvailable());

        // Normal value rounded to 2 decimals: 70 / 1.75^2 = 22.857142...
        patient.setHeightCm(new BigDecimal("175"));
        assertEquals(new BigDecimal("22.86"), patient.getBmiIfAvailable());

        // Exact value keeps scale of 2
        patient.setWeightKg(new BigDecimal("25"));
        patient.setHeightCm(new BigDecimal("100"));
        assertEquals(new BigDecimal("25.00"), patient.getBmiIfAvailable());

        // Exact tie rounds up (HALF_UP): 0.1 / 4 = 0.025 -> 0.03
        patient.setWeightKg(new BigDecimal("0.1"));
        patient.setHeightCm(new BigDecimal("200"));
        assertEquals(new BigDecimal("0.03"), patient.getBmiIfAvailable());
    }
}
