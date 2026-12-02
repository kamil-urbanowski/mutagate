package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientCreateRequest;
import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PatientServiceImplMutaGate2Test {

    @Test
    void createPatient_persistsAllRequestFieldsAndReturnsZeroMedicationCount() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository patientMedicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, patientMedicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        LocalDate dob = LocalDate.of(1980, 3, 20);
        PatientCreateRequest request = new PatientCreateRequest(
            "Alice",
            "Walker",
            dob,
            Patient.Gender.OTHER,
            new BigDecimal("70.25"),
            new BigDecimal("172.5"),
            "Some notes"
        );

        when(patientRepository.existsByUserAndFirstNameAndLastNameAndDateOfBirthAndActiveTrue(
            user, "Alice", "Walker", dob)).thenReturn(false);
        when(patientRepository.save(any(Patient.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        PatientResponse response = service.createPatient(request, user);

        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(captor.capture());
        Patient saved = captor.getValue();

        assertThat(saved.getFirstName()).isEqualTo("Alice");
        assertThat(saved.getLastName()).isEqualTo("Walker");
        assertThat(saved.getDateOfBirth()).isEqualTo(dob);
        assertThat(saved.getGender()).isEqualTo(Patient.Gender.OTHER);
        assertThat(saved.getWeightKg()).isEqualByComparingTo("70.25");
        assertThat(saved.getHeightCm()).isEqualByComparingTo("172.5");
        assertThat(saved.getNotes()).isEqualTo("Some notes");
        assertThat(saved.getUser()).isSameAs(user);

        assertThat(response.firstName()).isEqualTo("Alice");
        assertThat(response.lastName()).isEqualTo("Walker");
        assertThat(response.dateOfBirth()).isEqualTo(dob);
        assertThat(response.gender()).isEqualTo(Patient.Gender.OTHER);
        assertThat(response.weightKg()).isEqualByComparingTo("70.25");
        assertThat(response.heightCm()).isEqualByComparingTo("172.5");
        assertThat(response.notes()).isEqualTo("Some notes");
        assertThat(response.activeMedicationCount()).isZero();

        verifyNoInteractions(patientMedicationRepository);
    }
}
