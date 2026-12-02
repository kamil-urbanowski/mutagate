package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplMutaGate8Test {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientMedicationRepository patientMedicationRepository;

    @InjectMocks
    private PatientServiceImpl patientService;

    @Test
    void getAllPatients_returnsMappedResponseWithMedicationCount() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, user);

        when(patientRepository.findByUser(user)).thenReturn(List.of(patient));
        when(patientMedicationRepository.countByPatientAndActiveTrue(patient)).thenReturn(7L);

        List<PatientResponse> responses = patientService.getAllPatients(user);

        assertThat(responses).hasSize(1);
        assertThat(responses).doesNotContainNull();
        assertThat(responses.get(0).firstName()).isEqualTo("John");
        assertThat(responses.get(0).lastName()).isEqualTo("Doe");
        assertThat(responses.get(0).activeMedicationCount()).isEqualTo(7);
    }
}
