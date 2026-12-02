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
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimelineServiceImplMutaGate8Test {

    @Mock
    private MedicalEventRepository medicalEventRepository;

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @Test
    void createTimelineDataPoints_sortsMixedEventsAndDosagesByTimestamp() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime base = LocalDateTime.of(2024, 1, 10, 12, 0);
        LocalDateTime start = base.minusDays(1);
        LocalDateTime end = base.plusDays(1);

        // Events are added first, then dosages; the dosage is earliest chronologically
        MedicalEvent lateEvent = new MedicalEvent();
        lateEvent.setEventTime(base.plusHours(5));
        lateEvent.setTitle("Late event");
        lateEvent.setSeverity(MedicalEventSeverity.MILD);

        MedicalEvent midEvent = new MedicalEvent();
        midEvent.setEventTime(base.plusHours(2));
        midEvent.setTitle("Mid event");
        midEvent.setSeverity(MedicalEventSeverity.MILD);

        MedicationDosage earlyDosage = new MedicationDosage();
        earlyDosage.setAdministrationTime(base);
        earlyDosage.setDosageAmount(new BigDecimal("10"));

        MedicationDosage lastDosage = new MedicationDosage();
        lastDosage.setAdministrationTime(base.plusHours(8));
        lastDosage.setDosageAmount(new BigDecimal("20"));

        when(medicalEventRepository.findByPatientIdAndEventTimeBetween(eq(patientId), any(), any()))
                .thenReturn(Arrays.asList(lateEvent, midEvent));
        when(medicationDosageRepository.findByPatientIdAndAdministrationTimeBetween(eq(patientId), any(), any()))
                .thenReturn(Arrays.asList(lastDosage, earlyDosage));

        TimelineServiceImpl service = new TimelineServiceImpl(medicalEventRepository, medicationDosageRepository);

        List<TimelineDataPoint> result = service.createTimelineDataPoints(patientId, start, end);

        List<LocalDateTime> actual = result.stream().map(TimelineDataPoint::timestamp).toList();
        List<LocalDateTime> expected = Arrays.asList(
                base,
                base.plusHours(2),
                base.plusHours(5),
                base.plusHours(8));
        assertEquals(expected, actual);
        assertEquals("DOSAGE", result.get(0).eventType());
        assertEquals("EVENT", result.get(1).eventType());
        assertEquals("EVENT", result.get(2).eventType());
        assertEquals("DOSAGE", result.get(3).eventType());
    }
}
