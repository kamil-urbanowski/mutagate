package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate13Test {

    @Test
    void getEndDateReturnsValueSetAndNullByDefault() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getEndDate());

        LocalDateTime end = LocalDateTime.of(2030, 1, 15, 10, 30);
        pm.setEndDate(end);

        assertSame(end, pm.getEndDate());
    }
}
