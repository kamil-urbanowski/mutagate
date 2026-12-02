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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PatientServiceImplMutaGate14Test {

    @Test
    void updatePatient_changesGender() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository medRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, medRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        LocalDate dob = LocalDate.of(1990, 1, 1);
        Patient patient = new Patient("John", "Doe", dob, Patient.Gender.MALE, user);
        UUID id = UUID.randomUUID();

        when(patientRepository.findByIdAndUserAndActiveTrue(id, user)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));
        when(medRepository.countByPatientAndActiveTrue(any(Patient.class))).thenReturn(0L);

        PatientUpdateRequest request = new PatientUpdateRequest(
            "John", "Doe", dob, Patient.Gender.FEMALE,
            new BigDecimal("70.0"), new BigDecimal("175.0"), "notes");

        PatientResponse response = service.updatePatient(id, request, user);

        assertEquals(Patient.Gender.FEMALE, response.gender());
        assertEquals(Patient.Gender.FEMALE, patient.getGender());
    }
}
