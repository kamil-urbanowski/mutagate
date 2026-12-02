package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate3Test {

    private static class StubSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return "S:" + medicalText;
        }
    }

    @Test
    void mapToEntityCreateSetsSanitizedDescription() {
        MapperServiceImpl mapper = new MapperServiceImpl(new StubSanitizer());

        CreateMedicalEventRequest request = new CreateMedicalEventRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 2, 3, 4),
                "title",
                "some description",
                null,
                null,
                new BigDecimal("70.5"),
                new BigDecimal("170.0"),
                new BigDecimal("5.0")
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals("S:title", event.getTitle());
        assertEquals("S:some description", event.getDescription());
    }
}
