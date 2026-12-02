package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate18Test {

    @Test
    void getInstructionsReturnsValueSetAndReflectsUpdates() {
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("1.000"),
                "mg", PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        assertNull(pm.getInstructions());

        pm.setInstructions("Take with food");
        assertEquals("Take with food", pm.getInstructions());

        pm.setInstructions("Take before bed");
        assertEquals("Take before bed", pm.getInstructions());

        pm.setNotes("Some notes");
        assertEquals("Take before bed", pm.getInstructions());

        pm.setInstructions(null);
        assertNull(pm.getInstructions());
    }
}
