package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate27Test {

    static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void mapToEntityForUpdateDosageRequestCopiesId() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4);

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id,
                patientId,
                medicationId,
                time,
                new BigDecimal("2.5"),
                "mg",
                null,
                false,
                "some notes"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertEquals(id, result.getId());
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(time, result.getAdministrationTime());
        assertEquals(new BigDecimal("2.5"), result.getDosageAmount());
        assertEquals("some notes", result.getNotes());
    }
}
