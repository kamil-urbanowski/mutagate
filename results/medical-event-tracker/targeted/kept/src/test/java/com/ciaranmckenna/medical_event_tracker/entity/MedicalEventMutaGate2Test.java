package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicalEventMutaGate2Test {

    @Test
    void getDosageGiven_returnsValueSetViaSetterAndConstructor() {
        MedicalEvent event = new MedicalEvent();
        BigDecimal dosage = new BigDecimal("7.50");
        event.setDosageGiven(dosage);

        assertNotNull(event.getDosageGiven());
        assertSame(dosage, event.getDosageGiven());

        BigDecimal ctorDosage = new BigDecimal("12.25");
        MedicalEvent viaCtor = new MedicalEvent(
                UUID.randomUUID(),
                LocalDateTime.now().minusHours(1),
                "Title",
                "Description",
                MedicalEventSeverity.MILD,
                MedicalEventCategory.SYMPTOM,
                new BigDecimal("70.00"),
                new BigDecimal("175.00"),
                ctorDosage);

        assertNotNull(viaCtor.getDosageGiven());
        assertEquals(ctorDosage, viaCtor.getDosageGiven());
    }
}
