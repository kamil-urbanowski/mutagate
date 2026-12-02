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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplMutaGate13Test {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientMedicationRepository patientMedicationRepository;

    @Test
    void updatePatient_changesDateOfBirth() {
        User user = new User();
        UUID userId = UUID.randomUUID();
        user.setId(userId);

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, user);
        UUID patientId = UUID.randomUUID();

        LocalDate newDob = LocalDate.of(1985, 5, 5);
        PatientUpdateRequest request = new PatientUpdateRequest(
            "John", "Doe", newDob, Patient.Gender.MALE,
            new BigDecimal("70.0"), new BigDecimal("175.0"), "notes");

        when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(patient));
        when(patientRepository.existsByUserAndFirstNameAndLastNameAndDateOfBirthAndActiveTrue(
            any(User.class), anyString(), anyString(), any(LocalDate.class))).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));
        when(patientMedicationRepository.countByPatientAndActiveTrue(patient)).thenReturn(0L);

        PatientResponse response = new PatientServiceImpl(patientRepository, patientMedicationRepository)
            .updatePatient(patientId, request, user);

        assertEquals(newDob, patient.getDateOfBirth());
        assertEquals(newDob, response.dateOfBirth());
    }
}
