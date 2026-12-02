package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate20Test {

    @Test
    void getNotesReturnsValueSetAndNullByDefault() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getNotes());

        pm.setNotes("Take with food");
        assertEquals("Take with food", pm.getNotes());
    }
}
