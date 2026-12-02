package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate27Test {

    @Test
    void setDosageUnitReplacesValueAndAffectsDescriptionAndAllowsNull() {
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("2.5"), "mg",
                PatientMedication.Frequency.TWICE_DAILY, LocalDateTime.now().minusDays(1));

        assertEquals("mg", pm.getDosageUnit());

        pm.setDosageUnit("ml");
        assertEquals("ml", pm.getDosageUnit());
        assertEquals("2.5 ml twice daily", pm.getDosageDescription());

        pm.setDosageUnit("");
        assertEquals("", pm.getDosageUnit());

        pm.setDosageUnit(null);
        assertNull(pm.getDosageUnit());
        assertEquals("2.5 null twice daily", pm.getDosageDescription());
    }
}
