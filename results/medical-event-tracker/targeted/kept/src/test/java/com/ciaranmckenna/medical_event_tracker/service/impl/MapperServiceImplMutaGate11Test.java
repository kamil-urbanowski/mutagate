package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate11Test {

    static class StubSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return "sanitized:" + notes + ":" + maxLength;
        }
    }

    @Test
    void mapToEntityForCreateMedicationDosageRequestReturnsPopulatedEntity() {
        MapperServiceImpl mapper = new MapperServiceImpl(new StubSanitizer());

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 5, 10, 8, 30);
        BigDecimal amount = new BigDecimal("2.500");

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId, medicationId, time, amount, "mg", null, false, "some notes");

        MedicationDosage result = mapper.mapToEntity(request);

        assertNotNull(result);
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(time, result.getAdministrationTime());
        assertEquals(amount, result.getDosageAmount());
        assertEquals("sanitized:some notes:1000", result.getNotes());
    }
}
