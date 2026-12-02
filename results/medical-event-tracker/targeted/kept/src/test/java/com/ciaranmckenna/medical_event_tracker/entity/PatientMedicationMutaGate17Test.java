package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate17Test {

    @Test
    void getInstructionsReturnsValueSet() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getInstructions());

        pm.setInstructions("Take with food");
        assertEquals("Take with food", pm.getInstructions());
    }
}
