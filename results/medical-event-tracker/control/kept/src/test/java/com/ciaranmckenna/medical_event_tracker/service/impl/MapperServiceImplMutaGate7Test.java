package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class MapperServiceImplMutaGate7Test {

    static class RecordingSanitizer extends InputSanitizer {
        String receivedNotes;
        int receivedMaxLength = -1;
        int notesCalls = 0;
        int textCalls = 0;
        int medicalCalls = 0;

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            notesCalls++;
            receivedNotes = notes;
            receivedMaxLength = maxLength;
            return "SANITIZED:" + notes;
        }

        @Override
        public String sanitizeText(String input) {
            textCalls++;
            return "TEXT:" + input;
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            medicalCalls++;
            return "MED:" + medicalText;
        }
    }

    @Test
    void mapToEntityForCreateDosageSanitizesNotesWithLimitAndMapsFields() {
        RecordingSanitizer sanitizer = new RecordingSanitizer();
        MapperServiceImpl service = new MapperServiceImpl(sanitizer);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 3, 5, 10, 30);
        BigDecimal amount = new BigDecimal("2.500");

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId, medicationId, time, amount, "mg", null, true, "raw notes");

        MedicationDosage result = service.mapToEntity(request);

        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(time, result.getAdministrationTime());
        assertEquals(amount, result.getDosageAmount());
        assertNull(result.getSchedule());

        assertEquals("SANITIZED:raw notes", result.getNotes());
        assertEquals("raw notes", sanitizer.receivedNotes);
        assertEquals(1000, sanitizer.receivedMaxLength);
        assertEquals(1, sanitizer.notesCalls);
        assertEquals(0, sanitizer.textCalls);
        assertEquals(0, sanitizer.medicalCalls);

        // Fields not copied by this mapping stay at defaults
        assertNull(result.getId());
        assertNull(result.getDosageUnit());
        assertFalse(result.isAdministered());
    }
}
