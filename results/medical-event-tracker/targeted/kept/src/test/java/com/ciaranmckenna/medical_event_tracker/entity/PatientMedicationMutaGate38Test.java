package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMedicationMutaGate38Test {

    @Test
    void toStringContainsAllFieldsInExpectedFormat() {
        PatientMedication pm = new PatientMedication(
                null,
                null,
                new BigDecimal("2.5"),
                "mg",
                PatientMedication.Frequency.TWICE_DAILY,
                LocalDateTime.of(2020, 1, 1, 8, 0));

        String expected = "PatientMedication{id=null, patient=null, medication=null, "
                + "dosage=2.5 mg, frequency=TWICE_DAILY, active=true}";

        assertEquals(expected, pm.toString());
    }
}
