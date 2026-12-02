package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate35Test {

    @Test
    void isCurrentlyActiveReturnsFalseWhenEndDateHasPassed() {
        LocalDateTime now = LocalDateTime.now();

        PatientMedication expired = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, now.minusDays(10));
        expired.setEndDate(now.minusDays(1));

        assertFalse(expired.isCurrentlyActive());

        PatientMedication ongoing = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, now.minusDays(10));
        ongoing.setEndDate(now.plusDays(1));

        assertTrue(ongoing.isCurrentlyActive());
    }
}
