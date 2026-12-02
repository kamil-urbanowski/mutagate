package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate26Test {

    @Test
    void setDosageReplacesValueKeepsReferenceAndAffectsDescription() {
        PatientMedication pm = new PatientMedication(null, null, new BigDecimal("1.5"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        BigDecimal newDosage = new BigDecimal("250.125");
        pm.setDosage(newDosage);

        assertSame(newDosage, pm.getDosage());
        assertEquals("250.125 mg once daily", pm.getDosageDescription());

        pm.setDosage(new BigDecimal("2.50"));
        assertEquals("2.50 mg once daily", pm.getDosageDescription());

        pm.setDosage(null);
        assertNull(pm.getDosage());
        assertEquals("null mg once daily", pm.getDosageDescription());
    }
}
