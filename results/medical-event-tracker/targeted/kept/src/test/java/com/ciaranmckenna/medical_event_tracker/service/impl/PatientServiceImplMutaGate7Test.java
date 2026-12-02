package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class PatientServiceImplMutaGate7Test {

    @Test
    void findPatientsByAgeRange_returnsNonNullMappedResponses() {
        PatientRepository patientRepository = Mockito.mock(PatientRepository.class);
        PatientMedicationRepository medicationRepository = Mockito.mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, medicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, user);

        when(patientRepository.findByUserAndDateOfBirthBetween(eq(user), any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(List.of(patient));
        when(medicationRepository.countByPatientAndActiveTrue(patient)).thenReturn(4L);

        List<PatientResponse> responses = service.findPatientsByAgeRange(20, 40, user);

        assertEquals(1, responses.size());
        PatientResponse response = responses.get(0);
        assertNotNull(response);
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals(4, response.activeMedicationCount());
    }
}
