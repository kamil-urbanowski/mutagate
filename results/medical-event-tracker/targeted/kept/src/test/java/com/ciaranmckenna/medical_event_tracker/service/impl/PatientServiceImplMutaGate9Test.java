package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.DuplicatePatientException;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PatientServiceImplMutaGate9Test {

    @Test
    void updatePatient_duplicateCheckOnlyWhenNameOrDobChanged() {
        PatientRepository patientRepository = Mockito.mock(PatientRepository.class);
        PatientMedicationRepository medicationRepository = Mockito.mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, medicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());
        UUID patientId = UUID.randomUUID();
        LocalDate dob = LocalDate.of(1990, 1, 1);

        Mockito.when(patientRepository.existsByUserAndFirstNameAndLastNameAndDateOfBirthAndActiveTrue(
            Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);
        Mockito.when(patientRepository.save(Mockito.any(Patient.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // Scenario A: nothing identifying changed, so no duplicate check should block the update
        Patient unchanged = new Patient("John", "Doe", dob, Patient.Gender.MALE, user);
        Mockito.when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(unchanged));

        PatientUpdateRequest sameIdentity = new PatientUpdateRequest(
            "John", "Doe", dob, Patient.Gender.MALE,
            new BigDecimal("80.0"), new BigDecimal("180.0"), "new notes");

        PatientResponse response = service.updatePatient(patientId, sameIdentity, user);
        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.notes()).isEqualTo("new notes");

        // Scenario B: first name changed and a duplicate exists, so it must throw
        Patient toChange = new Patient("John", "Doe", dob, Patient.Gender.MALE, user);
        Mockito.when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(toChange));

        PatientUpdateRequest changedName = new PatientUpdateRequest(
            "Johnny", "Doe", dob, Patient.Gender.MALE,
            new BigDecimal("80.0"), new BigDecimal("180.0"), "notes");

        assertThatThrownBy(() -> service.updatePatient(patientId, changedName, user))
            .isInstanceOf(DuplicatePatientException.class);
    }
}
