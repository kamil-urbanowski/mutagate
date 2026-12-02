package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientCreateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MapperServiceImplMutaGate4Test {

    static class RecordingSanitizer extends InputSanitizer {
        final List<String> textInputs = new ArrayList<>();
        final List<Integer> noteMaxLengths = new ArrayList<>();

        @Override
        public String sanitizeText(String input) {
            textInputs.add(input);
            return "T(" + input + ")";
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            noteMaxLengths.add(maxLength);
            return "N(" + notes + ")";
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            return "M(" + medicalText + ")";
        }
    }

    @Test
    void mapToEntityPatientSanitizesFieldsAndCopiesOthers() {
        RecordingSanitizer sanitizer = new RecordingSanitizer();
        MapperServiceImpl service = new MapperServiceImpl(sanitizer);

        User user = new User("jdoe", "jdoe@example.com", "pw", "J", "D");
        LocalDate dob = LocalDate.of(1990, 5, 17);
        BigDecimal weight = new BigDecimal("72.50");
        BigDecimal height = new BigDecimal("180.25");

        PatientCreateRequest request = new PatientCreateRequest(
                "Alice", "Smith", dob, Patient.Gender.FEMALE, weight, height, "some notes");

        Patient patient = service.mapToEntity(request, user);

        assertEquals("T(Alice)", patient.getFirstName());
        assertEquals("T(Smith)", patient.getLastName());
        assertEquals(List.of("Alice", "Smith"), sanitizer.textInputs);
        assertEquals("N(some notes)", patient.getNotes());
        assertEquals(List.of(500), sanitizer.noteMaxLengths);
        assertEquals(dob, patient.getDateOfBirth());
        assertEquals(Patient.Gender.FEMALE, patient.getGender());
        assertEquals(weight, patient.getWeightKg());
        assertEquals(height, patient.getHeightCm());
        assertSame(user, patient.getUser());
    }
}
