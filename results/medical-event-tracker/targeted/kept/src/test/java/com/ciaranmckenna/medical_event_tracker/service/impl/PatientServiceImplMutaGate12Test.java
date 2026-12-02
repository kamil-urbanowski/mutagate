package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplMutaGate12Test {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientMedicationRepository patientMedicationRepository;

    @Test
    void updatePatient_changesFirstName() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, user);
        UUID patientId = UUID.randomUUID();

        when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(patient));
        when(patientRepository.existsByUserAndFirstNameAndLastNameAndDateOfBirthAndActiveTrue(
            any(), any(), any(), any())).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));
        when(patientMedicationRepository.countByPatientAndActiveTrue(patient)).thenReturn(0L);

        PatientUpdateRequest request = new PatientUpdateRequest(
            "Jonathan",
            "Doe",
            LocalDate.of(1990, 1, 1),
            Patient.Gender.MALE,
            new BigDecimal("70.0"),
            new BigDecimal("175.0"),
            "notes"
        );

        PatientServiceImpl service = new PatientServiceImpl(patientRepository, patientMedicationRepository);
        PatientResponse response = service.updatePatient(patientId, request, user);

        assertThat(patient.getFirstName()).isEqualTo("Jonathan");
        assertThat(response.firstName()).isEqualTo("Jonathan");
    }
}
