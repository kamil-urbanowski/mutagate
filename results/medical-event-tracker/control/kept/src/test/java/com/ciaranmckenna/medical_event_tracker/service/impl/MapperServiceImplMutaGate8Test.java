package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MapperServiceImplMutaGate8Test {

    static class RecordingSanitizer extends InputSanitizer {
        final List<String> textInputs = new ArrayList<>();
        final List<String> notesInputs = new ArrayList<>();
        final List<Integer> notesMaxLengths = new ArrayList<>();

        @Override
        public String sanitizeText(String input) {
            textInputs.add(input);
            return "T[" + input + "]";
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            notesInputs.add(notes);
            notesMaxLengths.add(maxLength);
            return "N[" + notes + "]";
        }
    }

    @Test
    void updateEntityFromRequestOverwritesAllFieldsUsingSanitizedValues() {
        RecordingSanitizer sanitizer = new RecordingSanitizer();
        MapperServiceImpl service = new MapperServiceImpl(sanitizer);

        User user = new User("jdoe", "jdoe@example.com", "pw", "John", "Doe");
        Patient patient = new Patient("OldFirst", "OldLast", LocalDate.of(2000, 1, 1),
                Patient.Gender.MALE, user);
        patient.setWeightKg(new BigDecimal("70.5"));
        patient.setHeightCm(new BigDecimal("180.0"));
        patient.setNotes("old notes");

        PatientUpdateRequest request = new PatientUpdateRequest(
                "NewFirst", "NewLast", LocalDate.of(1990, 5, 20),
                Patient.Gender.FEMALE, null, null, "new notes");

        service.updateEntityFromRequest(patient, request);

        assertEquals("T[NewFirst]", patient.getFirstName());
        assertEquals("T[NewLast]", patient.getLastName());
        assertEquals(LocalDate.of(1990, 5, 20), patient.getDateOfBirth());
        assertEquals(Patient.Gender.FEMALE, patient.getGender());
        assertNull(patient.getWeightKg());
        assertNull(patient.getHeightCm());
        assertEquals("N[new notes]", patient.getNotes());

        assertEquals(List.of("NewFirst", "NewLast"), sanitizer.textInputs);
        assertEquals(List.of("new notes"), sanitizer.notesInputs);
        assertEquals(List.of(500), sanitizer.notesMaxLengths);
        assertEquals(user, patient.getUser());
    }
}
