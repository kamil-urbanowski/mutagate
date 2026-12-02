package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate10Test {

    @Test
    void getDosageReturnsValueSetViaConstructorAndSetter() {
        BigDecimal initial = new BigDecimal("2.500");
        PatientMedication pm = new PatientMedication(
                null, null, initial, "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        assertSame(initial, pm.getDosage());

        BigDecimal updated = new BigDecimal("10.250");
        pm.setDosage(updated);
        assertEquals(updated, pm.getDosage());

        pm.setDosage(null);
        assertNull(pm.getDosage());
    }
}
