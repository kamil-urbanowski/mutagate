package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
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
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimelineServiceImplMutaGate1Test {

    @Mock
    private MedicalEventRepository medicalEventRepository;

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @Test
    void createTimelineDataPoints_InterleavedEventsAndDosages_AreSortedChronologically() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 2, 0, 0);

        MedicalEvent lateEvent = new MedicalEvent();
        lateEvent.setEventTime(start.plusHours(3));
        lateEvent.setTitle("Late Event");
        lateEvent.setSeverity(MedicalEventSeverity.SEVERE);

        MedicalEvent earlyEvent = new MedicalEvent();
        earlyEvent.setEventTime(start.plusHours(1));
        earlyEvent.setTitle("Early Event");
        earlyEvent.setSeverity(MedicalEventSeverity.MILD);

        MedicationDosage middleDosage = new MedicationDosage();
        middleDosage.setAdministrationTime(start.plusHours(2));
        middleDosage.setDosageAmount(new BigDecimal("250.0"));

        MedicationDosage lastDosage = new MedicationDosage();
        lastDosage.setAdministrationTime(start.plusHours(4));
        lastDosage.setDosageAmount(new BigDecimal("100.0"));

        when(medicalEventRepository.findByPatientIdAndEventTimeBetween(patientId, start, end))
                .thenReturn(Arrays.asList(lateEvent, earlyEvent));
        when(medicationDosageRepository.findByPatientIdAndAdministrationTimeBetween(patientId, start, end))
                .thenReturn(Arrays.asList(lastDosage, middleDosage));

        TimelineServiceImpl service = new TimelineServiceImpl(medicalEventRepository, medicationDosageRepository);

        List<TimelineDataPoint> result = service.createTimelineDataPoints(patientId, start, end);

        assertThat(result).hasSize(4);

        assertThat(result.get(0).timestamp()).isEqualTo(start.plusHours(1));
        assertThat(result.get(0).eventType()).isEqualTo("EVENT");
        assertThat(result.get(0).description()).isEqualTo("Early Event");
        assertThat(result.get(0).severity()).isEqualTo(MedicalEventSeverity.MILD);
        assertThat(result.get(0).value()).isNull();
        assertThat(result.get(0).unit()).isNull();

        assertThat(result.get(1).timestamp()).isEqualTo(start.plusHours(2));
        assertThat(result.get(1).eventType()).isEqualTo("DOSAGE");
        assertThat(result.get(1).value()).isEqualByComparingTo(new BigDecimal("250.0"));
        assertThat(result.get(1).unit()).isEqualTo("mg");
        assertThat(result.get(1).severity()).isNull();

        assertThat(result.get(2).timestamp()).isEqualTo(start.plusHours(3));
        assertThat(result.get(2).eventType()).isEqualTo("EVENT");
        assertThat(result.get(2).description()).isEqualTo("Late Event");
        assertThat(result.get(2).severity()).isEqualTo(MedicalEventSeverity.SEVERE);

        assertThat(result.get(3).timestamp()).isEqualTo(start.plusHours(4));
        assertThat(result.get(3).eventType()).isEqualTo("DOSAGE");
        assertThat(result.get(3).value()).isEqualByComparingTo(new BigDecimal("100.0"));

        verify(medicalEventRepository).findByPatientIdAndEventTimeBetween(patientId, start, end);
        verify(medicationDosageRepository).findByPatientIdAndAdministrationTimeBetween(patientId, start, end);
    }
}
