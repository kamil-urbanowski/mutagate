package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class PatientMedicationMutaGate16Test {

    @Test
    void getStartDateReflectsConstructorAndSetterValues() {
        PatientMedication empty = new PatientMedication();
        assertNull(empty.getStartDate());

        LocalDateTime first = LocalDateTime.of(2024, 3, 15, 8, 30, 45);
        PatientMedication med = new PatientMedication(
                null, null, new BigDecimal("1.5"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, first);
        assertSame(first, med.getStartDate());
        assertEquals(first, med.getStartDate());

        LocalDateTime second = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        med.setStartDate(second);
        assertSame(second, med.getStartDate());
        assertEquals(second, med.getStartDate());

        med.setStartDate(null);
        assertNull(med.getStartDate());
    }
}
