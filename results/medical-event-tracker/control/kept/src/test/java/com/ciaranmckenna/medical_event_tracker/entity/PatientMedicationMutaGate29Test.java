package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate29Test {

    @Test
    void setMorningTimeStoresOverwritesAndClearsValueWithoutAffectingEveningTime() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getMorningTime());

        LocalTime evening = LocalTime.of(20, 15);
        pm.setEveningTime(evening);

        LocalTime first = LocalTime.of(7, 30);
        pm.setMorningTime(first);
        assertEquals(first, pm.getMorningTime());
        assertEquals(evening, pm.getEveningTime());

        LocalTime second = LocalTime.of(9, 5, 30);
        pm.setMorningTime(second);
        assertEquals(second, pm.getMorningTime());
        assertEquals(evening, pm.getEveningTime());

        pm.setMorningTime(null);
        assertNull(pm.getMorningTime());
        assertEquals(evening, pm.getEveningTime());
    }
}
