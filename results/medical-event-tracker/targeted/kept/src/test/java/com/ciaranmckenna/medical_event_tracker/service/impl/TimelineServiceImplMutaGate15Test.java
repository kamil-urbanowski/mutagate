package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class TimelineServiceImplMutaGate15Test {

    @Test
    void generateTimelineAnalysis_invalidInputs_throwIllegalArgumentException() {
        MedicalEventRepository eventRepo = mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepo = mock(MedicationDosageRepository.class);
        when(eventRepo.findByPatientIdAndEventTimeBetween(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(dosageRepo.findByPatientIdAndAdministrationTimeBetween(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        TimelineServiceImpl service = new TimelineServiceImpl(eventRepo, dosageRepo);

        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 10, 0, 0);
        UUID patientId = UUID.randomUUID();

        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> service.generateTimelineAnalysis(null, start, end));
        assertEquals("Patient ID cannot be null", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> service.generateTimelineAnalysis(patientId, null, end));
        assertEquals("Start and end dates cannot be null", ex2.getMessage());

        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class,
                () -> service.generateTimelineAnalysis(patientId, start, null));
        assertEquals("Start and end dates cannot be null", ex3.getMessage());

        IllegalArgumentException ex4 = assertThrows(IllegalArgumentException.class,
                () -> service.generateTimelineAnalysis(patientId, end, start));
        assertEquals("Start date must be before end date", ex4.getMessage());
    }
}
