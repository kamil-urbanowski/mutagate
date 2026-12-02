package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate35Test {

    @Test
    void setNotesStoresOverwritesAndClearsValueWithoutAffectingOtherFields() {
        PatientMedication pm = new PatientMedication();
        pm.setInstructions("Take with food");
        pm.setDosageUnit("mg");

        assertNull(pm.getNotes());

        pm.setNotes("first note");
        assertEquals("first note", pm.getNotes());

        pm.setNotes("second note");
        assertEquals("second note", pm.getNotes());

        String longNotes = "x".repeat(600);
        pm.setNotes(longNotes);
        assertEquals(longNotes, pm.getNotes());

        pm.setNotes("");
        assertEquals("", pm.getNotes());

        pm.setNotes(null);
        assertNull(pm.getNotes());

        assertEquals("Take with food", pm.getInstructions());
        assertEquals("mg", pm.getDosageUnit());
        assertTrue(pm.isActive());
    }
}
