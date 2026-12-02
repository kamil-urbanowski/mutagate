package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate34Test {

    @Test
    void setInstructionsStoresValueOverwritesAndAcceptsNullWithoutAffectingOtherFields() {
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("2.500"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        assertNull(pm.getInstructions());

        pm.setNotes("some notes");

        String first = "Take with food";
        pm.setInstructions(first);
        assertSame(first, pm.getInstructions());

        pm.setInstructions("Take before bed");
        assertEquals("Take before bed", pm.getInstructions());

        pm.setInstructions("");
        assertEquals("", pm.getInstructions());

        pm.setInstructions(null);
        assertNull(pm.getInstructions());

        assertEquals("some notes", pm.getNotes());
        assertEquals(new BigDecimal("2.500"), pm.getDosage());
        assertEquals("mg", pm.getDosageUnit());
        assertEquals(PatientMedication.Frequency.ONCE_DAILY, pm.getFrequency());
    }
}
