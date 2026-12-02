package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PatientMedicationMutaGate11Test {

    @Test
    void getDosageDescriptionCombinesDosageUnitAndReadableFrequency() {
        PatientMedication pm = new PatientMedication(
                null,
                null,
                new BigDecimal("2.500"),
                "mg",
                PatientMedication.Frequency.THREE_TIMES_DAILY,
                LocalDateTime.now().minusDays(1));

        assertEquals("2.500 mg three times daily", pm.getDosageDescription());
    }
}
