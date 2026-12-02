package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMedicationMutaGate37Test {

    @Test
    void getDosageDescriptionFormatsDosageUnitAndFrequencyWithSpaces() {
        PatientMedication pm = new PatientMedication(
                null, null,
                new BigDecimal("2.500"),
                "mg",
                PatientMedication.Frequency.THREE_TIMES_DAILY,
                LocalDateTime.now().minusDays(1));

        assertEquals("2.500 mg three times daily", pm.getDosageDescription());

        pm.setDosage(new BigDecimal("10"));
        pm.setDosageUnit("ml");
        pm.setFrequency(PatientMedication.Frequency.AS_NEEDED);

        assertEquals("10 ml as needed", pm.getDosageDescription());

        pm.setFrequency(PatientMedication.Frequency.WEEKLY);

        assertEquals("10 ml weekly", pm.getDosageDescription());
    }
}
