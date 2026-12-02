package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMedicationMutaGate12Test {

    @Test
    void getDosageUnitReturnsValueSet() {
        PatientMedication pm = new PatientMedication(
                null,
                null,
                new BigDecimal("5.000"),
                "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));

        assertEquals("mg", pm.getDosageUnit());

        pm.setDosageUnit("ml");
        assertEquals("ml", pm.getDosageUnit());
    }
}
