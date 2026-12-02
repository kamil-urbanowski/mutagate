package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate26Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }
    }

    @Test
    void mapToEntityForUpdateRequestCopiesDosageGiven() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        BigDecimal dosage = new BigDecimal("12.50");
        UpdateMedicalEventRequest request = new UpdateMedicalEventRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 2, 3, 4),
                "title",
                "description",
                null,
                null,
                new BigDecimal("70.00"),
                new BigDecimal("170.00"),
                dosage
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals(dosage, event.getDosageGiven());
    }
}
