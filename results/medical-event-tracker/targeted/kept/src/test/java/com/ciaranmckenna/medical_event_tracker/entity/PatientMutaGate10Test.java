package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMutaGate10Test {

    @Test
    void getBmiIfAvailable_returnsNullWhenHeightIsExactlyZero() {
        Patient patient = new Patient();
        patient.setWeightKg(new BigDecimal("70.00"));
        patient.setHeightCm(BigDecimal.ZERO);

        assertNull(patient.getBmiIfAvailable());
    }
}
