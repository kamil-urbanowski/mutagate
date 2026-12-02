package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate5Test {

    @Test
    void mapToEntityCopiesPatientIdFromCreateMedicationDosageRequest() {
        MapperServiceImpl mapper = new MapperServiceImpl(new InputSanitizer());

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId,
                medicationId,
                administrationTime,
                new BigDecimal("2.5"),
                "mg",
                null,
                false,
                "Routine note"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
    }
}
