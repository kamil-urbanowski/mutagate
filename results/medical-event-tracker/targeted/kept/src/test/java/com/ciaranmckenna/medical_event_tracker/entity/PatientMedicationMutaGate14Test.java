package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate14Test {

    @Test
    void getEveningTimeReturnsValueSetBySetter() {
        PatientMedication medication = new PatientMedication();
        assertNull(medication.getEveningTime());

        LocalTime evening = LocalTime.of(20, 30);
        medication.setEveningTime(evening);

        assertEquals(evening, medication.getEveningTime());
    }
}
