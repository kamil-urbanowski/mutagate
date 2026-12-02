package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate11Test {

    @Test
    void getDosageUnitReflectsConstructorSetterAndNull() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getDosageUnit());

        PatientMedication created = new PatientMedication(
                null, null, new BigDecimal("2.5"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));
        assertEquals("mg", created.getDosageUnit());

        String unit = "ml";
        created.setDosageUnit(unit);
        assertSame(unit, created.getDosageUnit());

        created.setDosageUnit("tablets");
        assertEquals("tablets", created.getDosageUnit());

        created.setDosageUnit(null);
        assertNull(created.getDosageUnit());
    }
}
