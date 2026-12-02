package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate2Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }
    }

    @Test
    void mapToEntityCopiesMedicationIdFromCreateRequest() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        CreateMedicalEventRequest request = new CreateMedicalEventRequest(
                patientId,
                medicationId,
                LocalDateTime.of(2024, 1, 2, 3, 4),
                "Title",
                "Description",
                null,
                null,
                new BigDecimal("70.5"),
                new BigDecimal("170.0"),
                new BigDecimal("5.0")
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals(patientId, event.getPatientId());
        assertEquals(medicationId, event.getMedicationId());
    }
}
