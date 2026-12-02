package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate31Test {

    @Test
    void isCurrentlyActiveDependsOnEndDate() {
        LocalDateTime now = LocalDateTime.now();
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, now.minusDays(10));

        // No end date: still active
        pm.setEndDate(null);
        assertTrue(pm.isCurrentlyActive());

        // End date in the future: still active
        pm.setEndDate(now.plusDays(5));
        assertTrue(pm.isCurrentlyActive());

        // End date in the past: no longer active
        pm.setEndDate(now.minusDays(1));
        assertFalse(pm.isCurrentlyActive());
    }
}
