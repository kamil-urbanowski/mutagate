package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineAnalysis;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimelineServiceImplMutaGate9Test {

    @Test
    void generateMedicationTimeline_rejectsNullMedicationIdAndAcceptsNonNull() {
        MedicalEventRepository eventRepository = mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepository = mock(MedicationDosageRepository.class);
        TimelineServiceImpl service = new TimelineServiceImpl(eventRepository, dosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 8, 0, 0);

        when(eventRepository.findByPatientIdAndMedicationIdAndEventTimeBetween(
                any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(dosageRepository.findByPatientIdAndMedicationIdAndAdministrationTimeBetween(
                any(), any(), any(), any())).thenReturn(Collections.emptyList());

        // Null medication ID must be rejected
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationTimeline(patientId, null, start, end));
        assertEquals("Medication ID cannot be null", ex.getMessage());

        // Non-null medication ID must be accepted
        TimelineAnalysis analysis = service.generateMedicationTimeline(patientId, medicationId, start, end);
        assertNotNull(analysis);
        assertEquals(patientId, analysis.patientId());
        assertEquals(start, analysis.periodStart());
        assertEquals(end, analysis.periodEnd());
        assertTrue(analysis.dataPoints().isEmpty());
    }
}
