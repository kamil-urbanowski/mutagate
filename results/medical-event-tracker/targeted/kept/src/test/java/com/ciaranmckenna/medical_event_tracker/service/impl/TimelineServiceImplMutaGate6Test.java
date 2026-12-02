package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineAnalysis;
import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimelineServiceImplMutaGate6Test {

    @Test
    void generateMedicationTimeline_convertsEventIntoEventDataPoint() {
        MedicalEventRepository eventRepository = mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepository = mock(MedicationDosageRepository.class);
        TimelineServiceImpl service = new TimelineServiceImpl(eventRepository, dosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 0, 0);
        LocalDateTime eventTime = LocalDateTime.of(2024, 1, 15, 10, 30);

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setMedicationId(medicationId);
        event.setEventTime(eventTime);
        event.setTitle("Headache");
        event.setDescription("desc");
        event.setSeverity(MedicalEventSeverity.SEVERE);
        event.setCategory(MedicalEventCategory.SYMPTOM);
        event.setWeightKg(new BigDecimal("70.5"));
        event.setHeightCm(new BigDecimal("175.0"));

        when(eventRepository.findByPatientIdAndMedicationIdAndEventTimeBetween(
                patientId, medicationId, start, end)).thenReturn(List.of(event));
        when(dosageRepository.findByPatientIdAndMedicationIdAndAdministrationTimeBetween(
                patientId, medicationId, start, end)).thenReturn(Collections.emptyList());

        TimelineAnalysis analysis = service.generateMedicationTimeline(patientId, medicationId, start, end);

        assertNotNull(analysis);
        assertEquals(1, analysis.dataPoints().size());
        TimelineDataPoint point = analysis.dataPoints().get(0);
        assertNotNull(point);
        assertEquals("EVENT", point.eventType());
        assertEquals(eventTime, point.timestamp());
        assertEquals("Headache", point.description());
        assertEquals(MedicalEventSeverity.SEVERE, point.severity());
        assertNull(point.value());
        assertNull(point.unit());
        assertNotNull(point.bmi());
        assertEquals(0, new BigDecimal("23.0").compareTo(point.bmi()));
    }
}
