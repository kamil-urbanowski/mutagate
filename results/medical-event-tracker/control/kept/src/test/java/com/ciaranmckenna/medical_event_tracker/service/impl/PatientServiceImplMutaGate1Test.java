package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PatientServiceImplMutaGate1Test {

    @Test
    void updatePatient_unchangedIdentity_skipsDuplicateCheckAndAppliesOtherFields() {
        PatientRepository patientRepository = Mockito.mock(PatientRepository.class);
        PatientMedicationRepository medicationRepository = Mockito.mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, medicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        LocalDate dob = LocalDate.of(1990, 1, 1);
        Patient patient = new Patient("John", "Doe", dob, Patient.Gender.MALE, user);
        patient.setWeightKg(new BigDecimal("75.5"));
        patient.setHeightCm(new BigDecimal("180.0"));
        patient.setNotes("old notes");

        UUID patientId = UUID.randomUUID();
        when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);
        when(medicationRepository.countByPatientAndActiveTrue(patient)).thenReturn(4L);

        BigDecimal newWeight = new BigDecimal("80.25");
        BigDecimal newHeight = new BigDecimal("181.5");
        PatientUpdateRequest request = new PatientUpdateRequest(
            "John", "Doe", LocalDate.of(1990, 1, 1),
            Patient.Gender.OTHER, newWeight, newHeight, "new notes");

        PatientResponse response = service.updatePatient(patientId, request, user);

        verify(patientRepository, never()).existsByUserAndFirstNameAndLastNameAndDateOfBirthAndActiveTrue(
            any(User.class), anyString(), anyString(), any(LocalDate.class));
        verify(patientRepository).save(patient);

        assertThat(patient.getGender()).isEqualTo(Patient.Gender.OTHER);
        assertThat(patient.getWeightKg()).isEqualTo(newWeight);
        assertThat(patient.getHeightCm()).isEqualTo(newHeight);
        assertThat(patient.getNotes()).isEqualTo("new notes");

        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Doe");
        assertThat(response.dateOfBirth()).isEqualTo(dob);
        assertThat(response.gender()).isEqualTo(Patient.Gender.OTHER);
        assertThat(response.weightKg()).isEqualTo(newWeight);
        assertThat(response.heightCm()).isEqualTo(newHeight);
        assertThat(response.notes()).isEqualTo("new notes");
        assertThat(response.activeMedicationCount()).isEqualTo(4);
    }
}
