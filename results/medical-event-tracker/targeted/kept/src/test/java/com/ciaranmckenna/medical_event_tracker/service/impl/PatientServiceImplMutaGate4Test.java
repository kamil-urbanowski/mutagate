package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class PatientServiceImplMutaGate4Test {

    @Test
    void findPatientsByAgeRange_acceptsBoundaryValues() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository patientMedicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, patientMedicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        // minAge == 0, maxAge == 0, minAge == maxAge: all are valid boundaries
        List<PatientResponse> zeroRange = assertDoesNotThrow(
            () -> service.findPatientsByAgeRange(0, 0, user));
        assertTrue(zeroRange.isEmpty());

        // minAge == maxAge with a positive value is also valid
        List<PatientResponse> equalRange = assertDoesNotThrow(
            () -> service.findPatientsByAgeRange(5, 5, user));
        assertTrue(equalRange.isEmpty());

        verify(patientRepository, times(2))
            .findByUserAndDateOfBirthBetween(eq(user), any(LocalDate.class), any(LocalDate.class));
    }
}
