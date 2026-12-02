package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate21Test {

    @Test
    void getCreatedAtReturnsNullUntilPersistedAndThenReturnsStoredTimestamp() throws Exception {
        PatientMedication defaultConstructed = new PatientMedication();
        assertNull(defaultConstructed.getCreatedAt());

        LocalDateTime start = LocalDateTime.of(2020, 1, 1, 8, 0);
        PatientMedication medication = new PatientMedication(
                null, null, new BigDecimal("1.500"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, start);
        assertNull(medication.getCreatedAt());

        LocalDateTime created = LocalDateTime.of(2021, 5, 6, 7, 8, 9);
        Field field = PatientMedication.class.getDeclaredField("createdAt");
        field.setAccessible(true);
        field.set(medication, created);

        assertSame(created, medication.getCreatedAt());
        assertEquals(created, medication.getCreatedAt());
        assertEquals(start, medication.getStartDate());
        assertNull(defaultConstructed.getCreatedAt());
    }
}
