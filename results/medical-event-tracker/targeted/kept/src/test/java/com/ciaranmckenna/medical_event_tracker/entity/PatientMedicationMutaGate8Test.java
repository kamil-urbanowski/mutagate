package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate8Test {

    @Test
    void getAdditionalTimesReturnsValueSet() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getAdditionalTimes());

        String json = "[\"08:00\",\"14:00\",\"20:00\"]";
        pm.setAdditionalTimes(json);

        assertEquals(json, pm.getAdditionalTimes());
    }
}
