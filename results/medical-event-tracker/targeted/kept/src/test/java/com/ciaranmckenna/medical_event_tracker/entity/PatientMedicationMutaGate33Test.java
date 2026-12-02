package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;

class PatientMedicationMutaGate33Test {

    @Test
    void inactiveMedicationIsNotCurrentlyActive() {
        PatientMedication pm = new PatientMedication(
                null,
                null,
                new BigDecimal("1.000"),
                "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));
        pm.setActive(false);

        assertFalse(pm.isCurrentlyActive());
    }
}
