package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PatientMedicationMutaGate28Test {

    @Test
    void isCurrentlyActiveDependsOnActiveFlag() {
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));

        // Active, started in the past, no end date
        assertTrue(pm.isCurrentlyActive());

        // Inactive with otherwise valid dates
        pm.setActive(false);
        assertFalse(pm.isCurrentlyActive());
    }
}
