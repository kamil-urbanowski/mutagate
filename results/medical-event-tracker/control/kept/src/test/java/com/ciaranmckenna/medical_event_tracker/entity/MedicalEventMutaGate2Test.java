package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicalEventMutaGate2Test {

    @Test
    void nineArgConstructor_assignsAllFieldsAndLeavesOthersUnset() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.now().minusHours(3);
        String title = "Fever";
        String description = "High temperature";
        BigDecimal weight = new BigDecimal("70.50");
        BigDecimal height = new BigDecimal("175.00");
        BigDecimal dosage = new BigDecimal("5.25");

        MedicalEvent event = new MedicalEvent(patientId, eventTime, title, description,
                MedicalEventSeverity.SEVERE, MedicalEventCategory.ADVERSE_REACTION,
                weight, height, dosage);

        assertSame(patientId, event.getPatientId());
        assertSame(eventTime, event.getEventTime());
        assertSame(title, event.getTitle());
        assertSame(description, event.getDescription());
        assertEquals(MedicalEventSeverity.SEVERE, event.getSeverity());
        assertEquals(MedicalEventCategory.ADVERSE_REACTION, event.getCategory());
        assertSame(weight, event.getWeightKg());
        assertSame(height, event.getHeightCm());
        assertSame(dosage, event.getDosageGiven());

        assertNull(event.getMedicationId());
        assertNull(event.getId());
        assertNull(event.getCreatedAt());
        assertNull(event.getUpdatedAt());
    }
}
