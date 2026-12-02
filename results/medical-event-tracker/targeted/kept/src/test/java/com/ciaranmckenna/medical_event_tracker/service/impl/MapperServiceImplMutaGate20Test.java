package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate20Test {

    private static class MarkingSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return "S:" + medicalText;
        }
    }

    @Test
    void mapToEntityForUpdateRequestSetsSanitizedTitle() {
        MapperServiceImpl service = new MapperServiceImpl(new MarkingSanitizer());

        UpdateMedicalEventRequest request = new UpdateMedicalEventRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 2, 3, 4),
                "My title",
                "My description",
                null,
                null,
                new BigDecimal("70.5"),
                new BigDecimal("170.0"),
                new BigDecimal("5.0")
        );

        MedicalEvent event = service.mapToEntity(request);

        assertEquals("S:My title", event.getTitle());
        assertEquals("S:My description", event.getDescription());
    }
}
