package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PatientMedicationMutaGate31Test {

    @Test
    void setAdditionalTimesStoresValueAndAllowsOverwriteAndNull() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getAdditionalTimes());

        String json = "[\"08:00\",\"12:00\",\"20:00\"]";
        pm.setAdditionalTimes(json);
        assertEquals(json, pm.getAdditionalTimes());

        pm.setAdditionalTimes("[\"09:30\"]");
        assertEquals("[\"09:30\"]", pm.getAdditionalTimes());

        pm.setAdditionalTimes("");
        assertEquals("", pm.getAdditionalTimes());

        pm.setAdditionalTimes(null);
        assertNull(pm.getAdditionalTimes());
    }
}
