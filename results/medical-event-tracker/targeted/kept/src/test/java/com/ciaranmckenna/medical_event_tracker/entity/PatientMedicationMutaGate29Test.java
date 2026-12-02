package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate29Test {

    @Test
    void isCurrentlyActiveDependsOnStartDateBeingInThePast() {
        PatientMedication started = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));
        assertTrue(started.isCurrentlyActive());

        PatientMedication notYetStarted = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().plusDays(1));
        assertFalse(notYetStarted.isCurrentlyActive());
    }
}
