package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PatientMedicationMutaGate14Test {

    @Test
    void getEveningTimeReflectsSetValueAndIsIndependentOfMorningTime() {
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("1.5"),
                "mg", PatientMedication.Frequency.TWICE_DAILY, LocalDateTime.now().minusDays(1));

        assertNull(pm.getEveningTime());

        LocalTime morning = LocalTime.of(8, 15);
        LocalTime evening = LocalTime.of(20, 45, 30);

        pm.setMorningTime(morning);
        assertNull(pm.getEveningTime());

        pm.setEveningTime(evening);
        assertNotNull(pm.getEveningTime());
        assertEquals(evening, pm.getEveningTime());
        assertEquals(morning, pm.getMorningTime());
        assertNotEquals(pm.getMorningTime(), pm.getEveningTime());

        pm.setMorningTime(null);
        assertEquals(evening, pm.getEveningTime());

        LocalTime updated = LocalTime.of(21, 0);
        pm.setEveningTime(updated);
        assertEquals(updated, pm.getEveningTime());

        pm.setEveningTime(null);
        assertNull(pm.getEveningTime());
    }
}
