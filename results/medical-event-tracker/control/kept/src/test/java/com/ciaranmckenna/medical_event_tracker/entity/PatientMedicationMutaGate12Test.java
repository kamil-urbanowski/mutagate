package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate12Test {

    @Test
    void getFrequencyReflectsConstructorAndSetterValues() {
        PatientMedication empty = new PatientMedication();
        assertNull(empty.getFrequency());

        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("1.5"), "mg",
                PatientMedication.Frequency.TWICE_DAILY, LocalDateTime.now().minusDays(1));
        assertSame(PatientMedication.Frequency.TWICE_DAILY, pm.getFrequency());

        pm.setFrequency(PatientMedication.Frequency.WEEKLY);
        assertEquals(PatientMedication.Frequency.WEEKLY, pm.getFrequency());

        pm.setFrequency(null);
        assertNull(pm.getFrequency());
    }
}
