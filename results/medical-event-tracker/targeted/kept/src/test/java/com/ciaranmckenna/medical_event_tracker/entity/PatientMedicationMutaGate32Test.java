package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate32Test {

    @Test
    void isCurrentlyActiveReturnsTrueForActiveMedicationWithinDateRange() {
        PatientMedication pm = new PatientMedication(
                null,
                null,
                new BigDecimal("5.000"),
                "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));
        pm.setEndDate(LocalDateTime.now().plusDays(1));

        assertTrue(pm.isCurrentlyActive());
    }
}
