package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate3Test {

    @Test
    void isCurrentlyActiveEvaluatesActiveFlagStartDateAndEndDate() {
        LocalDateTime now = LocalDateTime.now();
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, now.minusDays(1));

        // started in the past, no end date
        assertTrue(pm.isCurrentlyActive());

        // end date in the future
        pm.setEndDate(now.plusDays(1));
        assertTrue(pm.isCurrentlyActive());

        // end date in the past
        pm.setEndDate(now.minusHours(1));
        assertFalse(pm.isCurrentlyActive());

        // no end date, start date in the future
        pm.setEndDate(null);
        pm.setStartDate(now.plusDays(1));
        assertFalse(pm.isCurrentlyActive());

        // valid dates but inactive flag
        pm.setStartDate(now.minusDays(1));
        pm.setActive(false);
        assertFalse(pm.isCurrentlyActive());

        // inactive even with a future end date
        pm.setEndDate(now.plusDays(1));
        assertFalse(pm.isCurrentlyActive());

        // reactivated
        pm.setActive(true);
        assertTrue(pm.isCurrentlyActive());

        // discontinue sets active false and end date to now
        pm.discontinue();
        assertFalse(pm.isCurrentlyActive());
    }
}
