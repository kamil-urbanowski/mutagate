package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PatientMedicationMutaGate33Test {

    @Test
    void setEndDateStoresValueAllowsOverwriteAndNullAndAffectsCurrentlyActive() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getEndDate());

        LocalDateTime start = LocalDateTime.now().minusDays(10);
        pm.setStartDate(start);

        LocalDateTime future = LocalDateTime.now().plusDays(5);
        pm.setEndDate(future);
        assertEquals(future, pm.getEndDate());
        assertTrue(pm.isCurrentlyActive());

        LocalDateTime past = LocalDateTime.now().minusDays(1);
        pm.setEndDate(past);
        assertEquals(past, pm.getEndDate());
        assertFalse(pm.isCurrentlyActive());

        pm.setEndDate(null);
        assertNull(pm.getEndDate());
        assertTrue(pm.isCurrentlyActive());

        // other fields untouched
        assertEquals(start, pm.getStartDate());
        assertTrue(pm.isActive());
    }
}
