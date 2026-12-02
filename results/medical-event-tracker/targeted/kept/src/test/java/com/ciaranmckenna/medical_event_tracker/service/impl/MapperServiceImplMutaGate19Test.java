package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate19Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }
    }

    @Test
    void mapToEntityForUpdateRequestCopiesEventTime() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2024, 5, 17, 10, 30, 15);

        UpdateMedicalEventRequest request = new UpdateMedicalEventRequest(
                id,
                patientId,
                medicationId,
                eventTime,
                "Title",
                "Description",
                null,
                null,
                new BigDecimal("70.5"),
                new BigDecimal("175.0"),
                new BigDecimal("5.0")
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals(eventTime, event.getEventTime());
        assertEquals(id, event.getId());
        assertEquals(patientId, event.getPatientId());
        assertEquals(medicationId, event.getMedicationId());
        assertEquals("Title", event.getTitle());
    }
}
