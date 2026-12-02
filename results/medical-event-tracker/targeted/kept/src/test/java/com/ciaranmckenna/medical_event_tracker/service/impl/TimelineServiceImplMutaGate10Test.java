package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class TimelineServiceImplMutaGate10Test {

    @Test
    void generateMedicationTimeline_invalidInputs_throwsIllegalArgumentException() {
        MedicalEventRepository eventRepository = mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepository = mock(MedicationDosageRepository.class);
        TimelineServiceImpl service = new TimelineServiceImpl(eventRepository, dosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 10, 0, 0);

        IllegalArgumentException nullPatient = assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationTimeline(null, medicationId, start, end));
        assertEquals("Patient ID cannot be null", nullPatient.getMessage());

        IllegalArgumentException nullStart = assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationTimeline(patientId, medicationId, null, end));
        assertEquals("Start and end dates cannot be null", nullStart.getMessage());

        IllegalArgumentException reversed = assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationTimeline(patientId, medicationId, end, start));
        assertEquals("Start date must be before end date", reversed.getMessage());
    }
}
