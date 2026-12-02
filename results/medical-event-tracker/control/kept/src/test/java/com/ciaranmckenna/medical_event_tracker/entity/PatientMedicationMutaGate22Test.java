package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate22Test {

    @Test
    void getUpdatedAtReturnsNullInitiallyAndReflectsFieldValueWithoutBeingAffectedByMutations() throws Exception {
        PatientMedication pm = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        assertNull(pm.getUpdatedAt());

        Field field = PatientMedication.class.getDeclaredField("updatedAt");
        field.setAccessible(true);
        LocalDateTime stamp = LocalDateTime.of(2024, 5, 17, 10, 30, 15);
        field.set(pm, stamp);

        assertSame(stamp, pm.getUpdatedAt());
        assertEquals(stamp, pm.getUpdatedAt());

        pm.setNotes("changed");
        pm.setDosage(new BigDecimal("2.000"));
        pm.discontinue();

        assertSame(stamp, pm.getUpdatedAt());
        assertNull(pm.getCreatedAt());
    }
}
