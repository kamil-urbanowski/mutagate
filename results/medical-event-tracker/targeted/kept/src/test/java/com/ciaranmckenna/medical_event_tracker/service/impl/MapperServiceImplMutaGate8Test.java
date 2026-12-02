package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate8Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void mapToEntityFromCreateDosageRequestCopiesAdministrationTime() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.of(2024, 5, 17, 8, 30, 15);
        BigDecimal amount = new BigDecimal("2.500");

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId,
                medicationId,
                administrationTime,
                amount,
                "mg",
                null,
                false,
                "some notes"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertEquals(administrationTime, result.getAdministrationTime());
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(amount, result.getDosageAmount());
        assertEquals("some notes", result.getNotes());
    }
}
