package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PatientServiceImplMutaGate2Test {

    @Test
    void findPatientsByAgeRange_zeroBoundsAreValid() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository patientMedicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, patientMedicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        // minAge == 0, maxAge == 0 and minAge == maxAge are all valid boundary values
        List<PatientResponse> responses = service.findPatientsByAgeRange(0, 0, user);

        assertThat(responses).isEmpty();
        verify(patientRepository).findByUserAndDateOfBirthBetween(
            eq(user), any(LocalDate.class), any(LocalDate.class));
    }
}
