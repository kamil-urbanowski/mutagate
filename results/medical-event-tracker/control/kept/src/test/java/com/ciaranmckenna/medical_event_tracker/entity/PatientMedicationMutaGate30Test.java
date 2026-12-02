package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate30Test {

    @Test
    void setEveningTimeStoresOverwritesAndClearsValueWithoutAffectingMorningTime() {
        PatientMedication medication = new PatientMedication();
        assertNull(medication.getEveningTime());

        LocalTime morning = LocalTime.of(8, 0);
        medication.setMorningTime(morning);

        LocalTime first = LocalTime.of(20, 30);
        medication.setEveningTime(first);
        assertSame(first, medication.getEveningTime());
        assertEquals(LocalTime.of(20, 30), medication.getEveningTime());
        assertEquals(morning, medication.getMorningTime());

        LocalTime second = LocalTime.of(21, 15, 30);
        medication.setEveningTime(second);
        assertEquals(second, medication.getEveningTime());
        assertEquals(morning, medication.getMorningTime());

        medication.setEveningTime(null);
        assertNull(medication.getEveningTime());
        assertEquals(morning, medication.getMorningTime());
    }
}
