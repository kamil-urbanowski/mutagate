package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate7Test {

    @Test
    void getIdReturnsNullForNewInstanceAndReturnsAssignedIdWithoutChangingOnMutation() throws Exception {
        PatientMedication medication = new PatientMedication(
                null, null, new BigDecimal("1.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        assertNull(medication.getId());

        UUID expected = UUID.randomUUID();
        Field idField = PatientMedication.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(medication, expected);

        assertSame(expected, medication.getId());
        assertEquals(expected, medication.getId());

        medication.setDosageUnit("ml");
        medication.discontinue();

        assertEquals(expected, medication.getId());
    }
}
