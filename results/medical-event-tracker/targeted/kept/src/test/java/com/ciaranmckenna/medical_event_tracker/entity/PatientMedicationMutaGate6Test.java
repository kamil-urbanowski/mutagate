package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class PatientMedicationMutaGate6Test {

    @Test
    void equalsReturnsFalseForNullAndDifferentClassButTrueForSameInstance() {
        PatientMedication medication = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        assertTrue(medication.equals(medication));
        assertFalse(medication.equals(null));
        assertFalse(medication.equals("not a patient medication"));
        assertFalse(medication.equals(new Object()));
        assertEquals(medication, new PatientMedication());
    }
}
