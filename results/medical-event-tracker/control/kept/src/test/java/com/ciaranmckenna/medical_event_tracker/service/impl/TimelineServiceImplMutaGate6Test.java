package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class TimelineServiceImplMutaGate6Test {

    @Test
    void constructor_wiresEachRepositoryToItsOwnRole() {
        MedicalEventRepository eventRepo = Mockito.mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepo = Mockito.mock(MedicationDosageRepository.class);

        TimelineServiceImpl service = new TimelineServiceImpl(eventRepo, dosageRepo);

        UUID patientId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 31, 0, 0);

        MedicalEvent event = new MedicalEvent();
        event.setEventTime(LocalDateTime.of(2026, 1, 10, 8, 0));
        event.setTitle("Seizure");
        event.setSeverity(MedicalEventSeverity.SEVERE);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setAdministrationTime(LocalDateTime.of(2026, 1, 5, 9, 0));
        dosage.setDosageAmount(new BigDecimal("250"));

        Mockito.when(eventRepo.findByPatientIdAndEventTimeBetween(patientId, start, end))
                .thenReturn(List.of(event));
        Mockito.when(dosageRepo.findByPatientIdAndAdministrationTimeBetween(patientId, start, end))
                .thenReturn(List.of(dosage));

        List<TimelineDataPoint> points = service.createTimelineDataPoints(patientId, start, end);

        assertEquals(2, points.size());
        // Dosage is earlier, so it comes first after sorting
        assertEquals("DOSAGE", points.get(0).eventType());
        assertEquals(dosage.getAdministrationTime(), points.get(0).timestamp());
        assertEquals("EVENT", points.get(1).eventType());
        assertEquals("Seizure", points.get(1).description());
        assertSame(MedicalEventSeverity.SEVERE, points.get(1).severity());
        assertNull(points.get(1).bmi());

        Mockito.verify(eventRepo).findByPatientIdAndEventTimeBetween(patientId, start, end);
        Mockito.verify(dosageRepo).findByPatientIdAndAdministrationTimeBetween(patientId, start, end);
        Mockito.verifyNoMoreInteractions(eventRepo, dosageRepo);
    }
}
