package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate28Test {

    @Test
    void setFrequencyReplacesValueAffectsDescriptionAndAllowsNull() {
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));

        assertEquals(PatientMedication.Frequency.ONCE_DAILY, pm.getFrequency());

        pm.setFrequency(PatientMedication.Frequency.THREE_TIMES_DAILY);
        assertEquals(PatientMedication.Frequency.THREE_TIMES_DAILY, pm.getFrequency());
        assertEquals("5.000 mg three times daily", pm.getDosageDescription());

        pm.setFrequency(PatientMedication.Frequency.AS_NEEDED);
        assertEquals(PatientMedication.Frequency.AS_NEEDED, pm.getFrequency());
        assertEquals("5.000 mg as needed", pm.getDosageDescription());

        pm.setFrequency(null);
        assertNull(pm.getFrequency());
    }
}
