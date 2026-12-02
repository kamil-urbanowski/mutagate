package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineAnalysis;
import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TimelineServiceImplMutaGate2Test {

    @Test
    void generateMedicationTimeline_mergesSortsAndUsesMedicationSpecificQueries() {
        MedicalEventRepository eventRepo = mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepo = mock(MedicationDosageRepository.class);
        TimelineServiceImpl service = new TimelineServiceImpl(eventRepo, dosageRepo);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 10, 0, 0);

        // Validation failures: nothing should touch the repositories
        assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationTimeline(patientId, null, start, end));
        assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationTimeline(null, medicationId, start, end));
        assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationTimeline(patientId, medicationId, end, start));
        verifyNoInteractions(eventRepo, dosageRepo);

        LocalDateTime t1 = LocalDateTime.of(2026, 1, 2, 8, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 1, 3, 9, 0);
        LocalDateTime t3 = LocalDateTime.of(2026, 1, 5, 10, 0);

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setMedicationId(medicationId);
        event.setEventTime(t2);
        event.setTitle("Nausea");
        event.setSeverity(MedicalEventSeverity.SEVERE);
        event.setCategory(MedicalEventCategory.SYMPTOM);
        event.setWeightKg(new BigDecimal("70.5"));
        event.setHeightCm(new BigDecimal("175.0"));

        MedicationDosage earlyDosage = new MedicationDosage();
        earlyDosage.setId(UUID.randomUUID());
        earlyDosage.setPatientId(patientId);
        earlyDosage.setMedicationId(medicationId);
        earlyDosage.setAdministrationTime(t1);
        earlyDosage.setDosageAmount(new BigDecimal("250"));

        MedicationDosage lateDosage = new MedicationDosage();
        lateDosage.setId(UUID.randomUUID());
        lateDosage.setPatientId(patientId);
        lateDosage.setMedicationId(medicationId);
        lateDosage.setAdministrationTime(t3);
        lateDosage.setDosageAmount(new BigDecimal("500"));

        when(eventRepo.findByPatientIdAndMedicationIdAndEventTimeBetween(patientId, medicationId, start, end))
                .thenReturn(List.of(event));
        // Returned out of chronological order to verify sorting
        when(dosageRepo.findByPatientIdAndMedicationIdAndAdministrationTimeBetween(patientId, medicationId, start, end))
                .thenReturn(List.of(lateDosage, earlyDosage));

        LocalDateTime before = LocalDateTime.now();
        TimelineAnalysis analysis = service.generateMedicationTimeline(patientId, medicationId, start, end);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(patientId, analysis.patientId());
        assertEquals(start, analysis.periodStart());
        assertEquals(end, analysis.periodEnd());
        assertFalse(analysis.generatedAt().isBefore(before));
        assertFalse(analysis.generatedAt().isAfter(after));

        List<TimelineDataPoint> points = analysis.dataPoints();
        assertEquals(3, points.size());

        assertEquals("DOSAGE", points.get(0).eventType());
        assertEquals(t1, points.get(0).timestamp());
        assertEquals(0, new BigDecimal("250").compareTo(points.get(0).value()));
        assertEquals("mg", points.get(0).unit());
        assertEquals("Medication Administration", points.get(0).description());
        assertNull(points.get(0).bmi());
        assertNull(points.get(0).severity());

        assertEquals("EVENT", points.get(1).eventType());
        assertEquals(t2, points.get(1).timestamp());
        assertEquals("Nausea", points.get(1).description());
        assertEquals(MedicalEventSeverity.SEVERE, points.get(1).severity());
        assertNull(points.get(1).value());
        assertNull(points.get(1).unit());
        assertEquals(0, new BigDecimal("23.0").compareTo(points.get(1).bmi()));

        assertEquals("DOSAGE", points.get(2).eventType());
        assertEquals(t3, points.get(2).timestamp());
        assertEquals(0, new BigDecimal("500").compareTo(points.get(2).value()));

        assertEquals(2, analysis.getTotalDosages());
        assertEquals(1, analysis.getTotalEvents());
        assertTrue(analysis.hasData());

        verify(eventRepo).findByPatientIdAndMedicationIdAndEventTimeBetween(patientId, medicationId, start, end);
        verify(dosageRepo).findByPatientIdAndMedicationIdAndAdministrationTimeBetween(patientId, medicationId, start, end);
        verifyNoMoreInteractions(eventRepo, dosageRepo);
    }
}
