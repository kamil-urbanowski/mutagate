package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PatientServiceImplMutaGate15Test {

    @Test
    void updatePatient_appliesNewHeight() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository medicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, medicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        LocalDate dob = LocalDate.of(1990, 1, 1);
        Patient patient = new Patient("John", "Doe", dob, Patient.Gender.MALE, user);
        patient.setWeightKg(new BigDecimal("75.5"));
        patient.setHeightCm(new BigDecimal("180.0"));

        UUID patientId = UUID.randomUUID();
        when(patientRepository.findByIdAndUserAndActiveTrue(patientId, user))
            .thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        PatientUpdateRequest request = new PatientUpdateRequest(
            "John", "Doe", dob, Patient.Gender.MALE,
            new BigDecimal("75.5"), new BigDecimal("190.0"), "notes");

        PatientResponse response = service.updatePatient(patientId, request, user);

        assertEquals(new BigDecimal("190.0"), patient.getHeightCm());
        assertEquals(new BigDecimal("190.0"), response.heightCm());
    }
}
