package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.DuplicatePatientException;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class PatientServiceImplMutaGate10Test {

    @Test
    void updatePatient_onlyLastNameChanged_checksForDuplicateAndThrows() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository medicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, medicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        LocalDate dob = LocalDate.of(1990, 1, 1);
        Patient patient = new Patient("John", "Doe", dob, Patient.Gender.MALE, user);

        UUID patientId = UUID.randomUUID();
        when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(patient));
        when(patientRepository.existsByUserAndFirstNameAndLastNameAndDateOfBirthAndActiveTrue(
            user, "John", "Smith", dob)).thenReturn(true);

        PatientUpdateRequest request = new PatientUpdateRequest(
            "John", "Smith", dob, Patient.Gender.MALE,
            new BigDecimal("70.0"), new BigDecimal("175.0"), "notes");

        assertThrows(DuplicatePatientException.class,
            () -> service.updatePatient(patientId, request, user));

        verify(patientRepository, never()).save(any(Patient.class));
    }
}
