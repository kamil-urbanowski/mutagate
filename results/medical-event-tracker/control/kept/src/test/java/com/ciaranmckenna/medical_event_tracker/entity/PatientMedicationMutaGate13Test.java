package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate13Test {

    @Test
    void getMorningTimeReflectsSetValueAndIsIndependentOfEveningTime() {
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.TWICE_DAILY, LocalDateTime.now().minusDays(1));

        // Default is null
        assertNull(pm.getMorningTime());

        LocalTime morning = LocalTime.of(8, 30);
        LocalTime evening = LocalTime.of(20, 15);

        pm.setMorningTime(morning);
        assertSame(morning, pm.getMorningTime());
        assertNull(pm.getEveningTime());

        pm.setEveningTime(evening);
        assertEquals(morning, pm.getMorningTime());
        assertEquals(evening, pm.getEveningTime());

        // Overwrite
        LocalTime newMorning = LocalTime.of(7, 0);
        pm.setMorningTime(newMorning);
        assertEquals(newMorning, pm.getMorningTime());
        assertEquals(evening, pm.getEveningTime());

        // Reset to null
        pm.setMorningTime(null);
        assertNull(pm.getMorningTime());
        assertEquals(evening, pm.getEveningTime());
    }
}
