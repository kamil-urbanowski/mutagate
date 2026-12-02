package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMedicationMutaGate10Test {

    @Test
    void getDosageReturnsValueFromConstructorAndSetterPreservingScale() {
        PatientMedication defaultInstance = new PatientMedication();
        assertNull(defaultInstance.getDosage());

        BigDecimal ctorDosage = new BigDecimal("2.500");
        PatientMedication pm = new PatientMedication(null, null, ctorDosage, "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));
        assertSame(ctorDosage, pm.getDosage());
        assertEquals(3, pm.getDosage().scale());

        BigDecimal newDosage = new BigDecimal("10.50");
        pm.setDosage(newDosage);
        assertSame(newDosage, pm.getDosage());
        assertEquals(0, new BigDecimal("10.5").compareTo(pm.getDosage()));
        assertEquals(2, pm.getDosage().scale());

        pm.setDosage(null);
        assertNull(pm.getDosage());
    }
}
