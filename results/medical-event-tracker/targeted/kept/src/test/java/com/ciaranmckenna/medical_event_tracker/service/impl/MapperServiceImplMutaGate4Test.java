package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate4Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }

        @Override
        public String sanitizeText(String input) {
            return input;
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void mapToEntityCopiesHeightFromCreateRequest() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2024, 1, 2, 3, 4);
        BigDecimal weight = new BigDecimal("70.50");
        BigDecimal height = new BigDecimal("170.50");
        BigDecimal dosage = new BigDecimal("2.00");

        CreateMedicalEventRequest request = new CreateMedicalEventRequest(
                patientId,
                medicationId,
                eventTime,
                "Title",
                "Description",
                null,
                null,
                weight,
                height,
                dosage
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals(height, event.getHeightCm());
        assertEquals(weight, event.getWeightKg());
        assertEquals(dosage, event.getDosageGiven());
        assertEquals(patientId, event.getPatientId());
    }
}
