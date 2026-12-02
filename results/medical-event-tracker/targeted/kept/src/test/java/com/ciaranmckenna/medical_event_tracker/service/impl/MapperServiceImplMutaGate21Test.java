package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate21Test {

    private static class StubSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return "clean:" + medicalText;
        }
    }

    @Test
    void mapToEntityForUpdateRequestSetsSanitizedDescription() {
        MapperServiceImpl mapper = new MapperServiceImpl(new StubSanitizer());

        UpdateMedicalEventRequest request = new UpdateMedicalEventRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 2, 3, 4),
                "the title",
                "the description",
                null,
                null,
                new BigDecimal("70.5"),
                new BigDecimal("170.0"),
                new BigDecimal("5.0")
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals("clean:the title", event.getTitle());
        assertEquals("clean:the description", event.getDescription());
    }
}
