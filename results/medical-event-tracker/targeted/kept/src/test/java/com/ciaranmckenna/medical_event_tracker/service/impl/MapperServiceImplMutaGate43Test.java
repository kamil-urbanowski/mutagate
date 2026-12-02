package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate43Test {

    @Test
    void updateEntityFromRequestCopiesHeight() {
        InputSanitizer sanitizer = new InputSanitizer();
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        Patient patient = new Patient("Old", "Name", LocalDate.of(1990, 1, 1),
                Patient.Gender.MALE, new User());
        patient.setHeightCm(new BigDecimal("100.00"));

        PatientUpdateRequest request = new PatientUpdateRequest(
                "John", "Smith", LocalDate.of(1985, 5, 5), Patient.Gender.FEMALE,
                new BigDecimal("70.50"), new BigDecimal("175.25"), "notes");

        mapper.updateEntityFromRequest(patient, request);

        assertEquals(new BigDecimal("175.25"), patient.getHeightCm());
    }
}
