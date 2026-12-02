package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate19Test {

    @Test
    void getNotesReflectsSetNotesAndDefaultsToNull() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getNotes());

        String notes = "Take with food";
        pm.setNotes(notes);
        assertSame(notes, pm.getNotes());

        pm.setNotes("");
        assertEquals("", pm.getNotes());

        pm.setNotes(null);
        assertNull(pm.getNotes());
    }
}
