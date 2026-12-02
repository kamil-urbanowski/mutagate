package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicalEventMutaGate1Test {

    @Test
    void tenArgConstructor_assignsEveryFieldAndLeavesGeneratedFieldsUnset() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2024, 3, 15, 10, 30);
        String title = "Rash after dose";
        String description = "Red rash on forearms";
        BigDecimal weight = new BigDecimal("70.50");
        BigDecimal height = new BigDecimal("175.25");
        BigDecimal dosage = new BigDecimal("12.75");

        MedicalEvent event = new MedicalEvent(patientId, medicationId, eventTime, title,
                description, MedicalEventSeverity.SEVERE, MedicalEventCategory.ADVERSE_REACTION,
                weight, height, dosage);

        assertEquals(patientId, event.getPatientId());
        assertEquals(medicationId, event.getMedicationId());
        assertEquals(eventTime, event.getEventTime());
        assertEquals(title, event.getTitle());
        assertEquals(description, event.getDescription());
        assertEquals(MedicalEventSeverity.SEVERE, event.getSeverity());
        assertEquals(MedicalEventCategory.ADVERSE_REACTION, event.getCategory());
        assertSame(weight, event.getWeightKg());
        assertSame(height, event.getHeightCm());
        assertSame(dosage, event.getDosageGiven());
        assertNull(event.getId());
        assertNull(event.getCreatedAt());
        assertNull(event.getUpdatedAt());
    }
}
