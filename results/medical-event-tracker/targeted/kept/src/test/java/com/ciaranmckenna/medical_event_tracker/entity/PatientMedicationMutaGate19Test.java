package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PatientMedicationMutaGate19Test {

    @Test
    void getMorningTimeReturnsValueSet() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getMorningTime());

        LocalTime time = LocalTime.of(8, 30);
        pm.setMorningTime(time);

        assertEquals(time, pm.getMorningTime());
    }
}
