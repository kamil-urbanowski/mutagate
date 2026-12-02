package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate12Test {

    static class MarkingSanitizer extends InputSanitizer {
        int medicalCalls = 0;

        @Override
        public String sanitizeMedicalData(String medicalText) {
            medicalCalls++;
            return "SANITIZED:" + medicalText;
        }
    }

    @Test
    void constructorStoresInjectedSanitizerAndMapperUsesIt() {
        MarkingSanitizer sanitizer = new MarkingSanitizer();
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);
        assertNotNull(mapper);

        CreateMedicalEventRequest request = new CreateMedicalEventRequest(
                UUID.randomUUID(),
                null,
                LocalDateTime.of(2024, 1, 1, 10, 0),
                "headache",
                "mild pain",
                null,
                null,
                new BigDecimal("70.5"),
                null,
                BigDecimal.ZERO
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals("SANITIZED:headache", event.getTitle());
        assertEquals("SANITIZED:mild pain", event.getDescription());
        assertEquals(2, sanitizer.medicalCalls);
    }
}
