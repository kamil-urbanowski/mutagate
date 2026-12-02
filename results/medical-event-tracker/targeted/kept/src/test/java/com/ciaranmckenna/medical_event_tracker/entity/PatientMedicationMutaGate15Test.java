package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PatientMedicationMutaGate15Test {

    @Test
    void getFrequencyReturnsFrequencySetOnConstructionAndSetter() {
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.TWICE_DAILY, LocalDateTime.now().minusDays(1));

        assertNotNull(pm.getFrequency());
        assertEquals(PatientMedication.Frequency.TWICE_DAILY, pm.getFrequency());

        pm.setFrequency(PatientMedication.Frequency.WEEKLY);
        assertEquals(PatientMedication.Frequency.WEEKLY, pm.getFrequency());
    }
}
