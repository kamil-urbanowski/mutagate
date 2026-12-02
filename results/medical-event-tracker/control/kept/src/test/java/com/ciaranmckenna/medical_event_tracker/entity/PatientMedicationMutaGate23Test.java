package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate23Test {

    @Test
    void getVersionReturnsNullForNewInstanceAndReflectsStoredValue() throws Exception {
        PatientMedication defaultInstance = new PatientMedication();
        assertNull(defaultInstance.getVersion());

        PatientMedication created = new PatientMedication(
                null, null, new BigDecimal("1.5"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));
        assertNull(created.getVersion());

        Field versionField = PatientMedication.class.getDeclaredField("version");
        versionField.setAccessible(true);

        versionField.set(created, 7L);
        assertEquals(Long.valueOf(7L), created.getVersion());

        versionField.set(created, 0L);
        assertEquals(Long.valueOf(0L), created.getVersion());

        versionField.set(created, null);
        assertNull(created.getVersion());
    }
}
