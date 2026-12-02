package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MapperServiceImplMutaGate2Test {

    static class RecordingSanitizer extends InputSanitizer {
        final List<String> medicalInputs = new ArrayList<>();

        @Override
        public String sanitizeMedicalData(String medicalText) {
            medicalInputs.add(medicalText);
            return medicalText == null ? null : "clean[" + medicalText + "]";
        }
    }

    @Test
    void mapsUpdateRequestToEntityWithSanitizedTitleAndDescription() {
        RecordingSanitizer sanitizer = new RecordingSanitizer();
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2024, 5, 6, 7, 8, 9);
        BigDecimal weight = new BigDecimal("70.50");
        BigDecimal height = new BigDecimal("175.25");
        BigDecimal dosage = new BigDecimal("12.75");

        UpdateMedicalEventRequest request = new UpdateMedicalEventRequest(
                id, patientId, medicationId, eventTime,
                "my title", "my description",
                null, null,
                weight, height, dosage);

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals(id, event.getId());
        assertEquals(patientId, event.getPatientId());
        assertEquals(medicationId, event.getMedicationId());
        assertEquals(eventTime, event.getEventTime());
        assertEquals("clean[my title]", event.getTitle());
        assertEquals("clean[my description]", event.getDescription());
        assertEquals(weight, event.getWeightKg());
        assertEquals(height, event.getHeightCm());
        assertEquals(dosage, event.getDosageGiven());
        assertNull(event.getSeverity());
        assertNull(event.getCategory());
        assertNull(event.getCreatedAt());
        assertNull(event.getUpdatedAt());
        assertEquals(List.of("my title", "my description"), sanitizer.medicalInputs);
    }
}
