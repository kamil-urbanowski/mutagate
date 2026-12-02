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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PatientServiceImplMutaGate11Test {

    @Test
    void updatePatient_onlyDateOfBirthChangedToExistingPatient_throwsDuplicate() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository patientMedicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, patientMedicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, user);
        UUID patientId = UUID.randomUUID();
        LocalDate newDob = LocalDate.of(1991, 2, 2);

        PatientUpdateRequest request = new PatientUpdateRequest(
            "John", "Doe", newDob, Patient.Gender.MALE,
            new BigDecimal("70.0"), new BigDecimal("175.0"), "notes");

        when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(patient));
        when(patientRepository.existsByUserAndFirstNameAndLastNameAndDateOfBirthAndActiveTrue(
            user, "John", "Doe", newDob)).thenReturn(true);

        assertThatThrownBy(() -> service.updatePatient(patientId, request, user))
            .isInstanceOf(DuplicatePatientException.class);

        verify(patientRepository, never()).save(any(Patient.class));
    }
}
