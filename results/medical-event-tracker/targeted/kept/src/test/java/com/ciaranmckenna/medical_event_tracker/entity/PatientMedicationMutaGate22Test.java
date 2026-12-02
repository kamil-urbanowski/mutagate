package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PatientMedicationMutaGate22Test {

    @Test
    void getStartDateReturnsValueFromConstructorAndSetter() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 15, 8, 30);
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, start);

        assertNotNull(pm.getStartDate());
        assertEquals(start, pm.getStartDate());

        LocalDateTime other = LocalDateTime.of(2023, 6, 1, 12, 0);
        pm.setStartDate(other);
        assertNotNull(pm.getStartDate());
        assertEquals(other, pm.getStartDate());
    }
}
