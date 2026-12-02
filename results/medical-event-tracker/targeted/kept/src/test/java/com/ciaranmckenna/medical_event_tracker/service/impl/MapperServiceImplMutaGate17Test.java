package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate17Test {

    @Test
    void mapToEntityFromUpdateRequestCopiesPatientId() {
        MapperServiceImpl mapper = new MapperServiceImpl(new InputSanitizer());

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        UpdateMedicalEventRequest request = new UpdateMedicalEventRequest(
                id,
                patientId,
                medicationId,
                LocalDateTime.of(2024, 1, 15, 10, 30),
                "Headache",
                "Mild headache",
                null,
                null,
                new BigDecimal("70.50"),
                new BigDecimal("175.00"),
                new BigDecimal("5.00")
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertEquals(patientId, event.getPatientId());
        assertEquals(id, event.getId());
        assertEquals(medicationId, event.getMedicationId());
    }
}
