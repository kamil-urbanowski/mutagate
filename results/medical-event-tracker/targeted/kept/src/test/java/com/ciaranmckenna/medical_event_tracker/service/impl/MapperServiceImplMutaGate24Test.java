package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate24Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }
    }

    @Test
    void mapToEntityFromUpdateRequestCopiesWeightKg() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2024, 5, 17, 10, 30);
        BigDecimal weight = new BigDecimal("72.45");
        BigDecimal height = new BigDecimal("180.50");
        BigDecimal dosage = new BigDecimal("25.00");

        UpdateMedicalEventRequest request = new UpdateMedicalEventRequest(
                id, patientId, medicationId, eventTime,
                "Title", "Description",
                null, null,
                weight, height, dosage);

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals(weight, event.getWeightKg());
        assertEquals(height, event.getHeightCm());
        assertEquals(dosage, event.getDosageGiven());
        assertEquals(id, event.getId());
    }
}
