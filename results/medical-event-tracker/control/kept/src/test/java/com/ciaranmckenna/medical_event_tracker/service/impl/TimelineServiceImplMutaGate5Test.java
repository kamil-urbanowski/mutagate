package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineAnalysis;
import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TimelineServiceImplMutaGate5Test {

    @Test
    void generateTimelineAnalysis_populatesRecordSortsPointsAndValidatesInputs() {
        MedicalEventRepository eventRepo = mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepo = mock(MedicationDosageRepository.class);
        TimelineServiceImpl service = new TimelineServiceImpl(eventRepo, dosageRepo);

        UUID patientId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 1, 31, 0, 0);

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setEventTime(LocalDateTime.of(2025, 1, 20, 12, 0));
        event.setTitle("Late event");
        event.setSeverity(MedicalEventSeverity.SEVERE);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(UUID.randomUUID());
        dosage.setPatientId(patientId);
        dosage.setAdministrationTime(LocalDateTime.of(2025, 1, 5, 8, 0));
        dosage.setDosageAmount(new BigDecimal("250"));

        when(eventRepo.findByPatientIdAndEventTimeBetween(patientId, start, end)).thenReturn(List.of(event));
        when(dosageRepo.findByPatientIdAndAdministrationTimeBetween(patientId, start, end)).thenReturn(List.of(dosage));

        LocalDateTime before = LocalDateTime.now();
        TimelineAnalysis analysis = service.generateTimelineAnalysis(patientId, start, end);
        LocalDateTime after = LocalDateTime.now();

        assertThat(analysis.patientId()).isEqualTo(patientId);
        assertThat(analysis.periodStart()).isEqualTo(start);
        assertThat(analysis.periodEnd()).isEqualTo(end);
        assertThat(analysis.generatedAt()).isNotNull();
        assertThat(analysis.generatedAt()).isAfterOrEqualTo(before);
        assertThat(analysis.generatedAt()).isBeforeOrEqualTo(after);

        List<TimelineDataPoint> points = analysis.dataPoints();
        assertThat(points).hasSize(2);
        assertThat(points.get(0).eventType()).isEqualTo("DOSAGE");
        assertThat(points.get(0).timestamp()).isEqualTo(dosage.getAdministrationTime());
        assertThat(points.get(1).eventType()).isEqualTo("EVENT");
        assertThat(points.get(1).description()).isEqualTo("Late event");
        assertThat(points.get(1).severity()).isEqualTo(MedicalEventSeverity.SEVERE);

        // Validation failures happen before any repository access
        MedicalEventRepository eventRepo2 = mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepo2 = mock(MedicationDosageRepository.class);
        TimelineServiceImpl strict = new TimelineServiceImpl(eventRepo2, dosageRepo2);

        assertThatThrownBy(() -> strict.generateTimelineAnalysis(null, start, end))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Patient ID cannot be null");
        assertThatThrownBy(() -> strict.generateTimelineAnalysis(patientId, null, end))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start and end dates cannot be null");
        assertThatThrownBy(() -> strict.generateTimelineAnalysis(patientId, start, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start and end dates cannot be null");
        assertThatThrownBy(() -> strict.generateTimelineAnalysis(patientId, end, start))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be before end date");

        verifyNoInteractions(eventRepo2, dosageRepo2);
    }
}
