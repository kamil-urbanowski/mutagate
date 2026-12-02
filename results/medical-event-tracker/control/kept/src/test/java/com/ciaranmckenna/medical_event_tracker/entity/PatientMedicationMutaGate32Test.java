package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PatientMedicationMutaGate32Test {

    @Test
    void setStartDateReplacesValueAndAffectsCurrentlyActive() {
        LocalDateTime original = LocalDateTime.now().minusDays(10);
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, original);
        assertSame(original, pm.getStartDate());
        assertTrue(pm.isCurrentlyActive());

        LocalDateTime future = LocalDateTime.now().plusDays(5);
        pm.setStartDate(future);
        assertSame(future, pm.getStartDate());
        assertEquals(future, pm.getStartDate());
        assertFalse(pm.isCurrentlyActive());

        LocalDateTime past = LocalDateTime.now().minusHours(1);
        pm.setStartDate(past);
        assertSame(past, pm.getStartDate());
        assertTrue(pm.isCurrentlyActive());

        pm.setStartDate(null);
        assertNull(pm.getStartDate());
    }
}
