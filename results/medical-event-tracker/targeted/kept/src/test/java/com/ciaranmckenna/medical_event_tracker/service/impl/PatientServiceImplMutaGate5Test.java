package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PatientServiceImplMutaGate5Test {

    @Test
    void findPatientsByAgeRange_usesMaxAgePlusOneYearsForEarliestBirthDate() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository patientMedicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, patientMedicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        when(patientRepository.findByUserAndDateOfBirthBetween(any(User.class), any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.emptyList());

        LocalDate beforeMin = LocalDate.now().minusYears(31);
        LocalDate beforeMax = LocalDate.now().minusYears(20);

        service.findPatientsByAgeRange(20, 30, user);

        LocalDate afterMin = LocalDate.now().minusYears(31);
        LocalDate afterMax = LocalDate.now().minusYears(20);

        ArgumentCaptor<LocalDate> startCaptor = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> endCaptor = ArgumentCaptor.forClass(LocalDate.class);
        verify(patientRepository).findByUserAndDateOfBirthBetween(eq(user), startCaptor.capture(), endCaptor.capture());

        assertThat(startCaptor.getValue()).isIn(beforeMin, afterMin);
        assertThat(endCaptor.getValue()).isIn(beforeMax, afterMax);
    }
}
