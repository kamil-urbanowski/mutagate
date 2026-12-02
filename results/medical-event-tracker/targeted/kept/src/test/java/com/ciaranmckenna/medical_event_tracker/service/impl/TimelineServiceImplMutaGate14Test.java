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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimelineServiceImplMutaGate14Test {

    @Mock
    private MedicalEventRepository medicalEventRepository;

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @Test
    void generateMedicationTimeline_ReturnsAnalysisWithSortedDataPoints() {
        TimelineServiceImpl service = new TimelineServiceImpl(medicalEventRepository, medicationDosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 10, 0, 0);

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setMedicationId(medicationId);
        event.setEventTime(LocalDateTime.of(2024, 1, 5, 12, 0));
        event.setTitle("Headache");
        event.setSeverity(MedicalEventSeverity.MODERATE);
        event.setCategory(MedicalEventCategory.SYMPTOM);
        event.setWeightKg(new BigDecimal("70.5"));
        event.setHeightCm(new BigDecimal("175.0"));

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(UUID.randomUUID());
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(LocalDateTime.of(2024, 1, 3, 8, 0));
        dosage.setDosageAmount(new BigDecimal("500"));

        when(medicalEventRepository.findByPatientIdAndMedicationIdAndEventTimeBetween(
                patientId, medicationId, start, end)).thenReturn(List.of(event));
        when(medicationDosageRepository.findByPatientIdAndMedicationIdAndAdministrationTimeBetween(
                patientId, medicationId, start, end)).thenReturn(List.of(dosage));

        TimelineAnalysis result = service.generateMedicationTimeline(patientId, medicationId, start, end);

        assertThat(result).isNotNull();
        assertThat(result.patientId()).isEqualTo(patientId);
        assertThat(result.periodStart()).isEqualTo(start);
        assertThat(result.periodEnd()).isEqualTo(end);
        assertThat(result.generatedAt()).isNotNull();
        assertThat(result.dataPoints()).hasSize(2);

        TimelineDataPoint first = result.dataPoints().get(0);
        TimelineDataPoint second = result.dataPoints().get(1);
        assertThat(first.eventType()).isEqualTo("DOSAGE");
        assertThat(first.timestamp()).isEqualTo(LocalDateTime.of(2024, 1, 3, 8, 0));
        assertThat(second.eventType()).isEqualTo("EVENT");
        assertThat(second.description()).isEqualTo("Headache");
        assertThat(second.bmi()).isEqualByComparingTo(new BigDecimal("23.0"));
    }
}
