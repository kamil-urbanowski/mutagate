package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate15Test {

    @Test
    void getAdditionalTimesReturnsDefaultNullThenExactValueSetAndUpdates() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getAdditionalTimes());

        String json = "[\"08:00\",\"12:30\",\"20:15\"]";
        pm.setAdditionalTimes(json);
        assertEquals(json, pm.getAdditionalTimes());

        pm.setAdditionalTimes("[\"06:00\"]");
        assertEquals("[\"06:00\"]", pm.getAdditionalTimes());

        pm.setAdditionalTimes(null);
        assertNull(pm.getAdditionalTimes());
    }
}
