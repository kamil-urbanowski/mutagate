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
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate13Test {

    @Test
    void generateMedicationTimeline_sortsDataPointsChronologicallyAcrossEventsAndDosages() {
        MedicalEventRepository eventRepository = Mockito.mock(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepository = Mockito.mock(MedicationDosageRepository.class);
        TimelineServiceImpl service = new TimelineServiceImpl(eventRepository, dosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 0, 0);

        LocalDateTime dosageTime = LocalDateTime.of(2024, 1, 5, 8, 0);
        LocalDateTime laterEventTime = LocalDateTime.of(2024, 1, 10, 12, 0);
        LocalDateTime earlierEventTime = LocalDateTime.of(2024, 1, 7, 9, 0);

        // Events are added to the list first; the later one is listed before the earlier one.
        MedicalEvent laterEvent = new MedicalEvent();
        laterEvent.setId(UUID.randomUUID());
        laterEvent.setPatientId(patientId);
        laterEvent.setMedicationId(medicationId);
        laterEvent.setEventTime(laterEventTime);
        laterEvent.setTitle("Later event");
        laterEvent.setSeverity(MedicalEventSeverity.MILD);
        laterEvent.setCategory(MedicalEventCategory.SYMPTOM);

        MedicalEvent earlierEvent = new MedicalEvent();
        earlierEvent.setId(UUID.randomUUID());
        earlierEvent.setPatientId(patientId);
        earlierEvent.setMedicationId(medicationId);
        earlierEvent.setEventTime(earlierEventTime);
        earlierEvent.setTitle("Earlier event");
        earlierEvent.setSeverity(MedicalEventSeverity.MILD);
        earlierEvent.setCategory(MedicalEventCategory.SYMPTOM);

        // The dosage is the earliest of all but is added after the events.
        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(UUID.randomUUID());
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(dosageTime);
        dosage.setDosageAmount(new BigDecimal("10.0"));
        dosage.setDosageUnit("mg");

        Mockito.when(eventRepository.findByPatientIdAndMedicationIdAndEventTimeBetween(
                patientId, medicationId, start, end)).thenReturn(List.of(laterEvent, earlierEvent));
        Mockito.when(dosageRepository.findByPatientIdAndMedicationIdAndAdministrationTimeBetween(
                patientId, medicationId, start, end)).thenReturn(List.of(dosage));

        TimelineAnalysis analysis = service.generateMedicationTimeline(patientId, medicationId, start, end);

        List<TimelineDataPoint> points = analysis.dataPoints();
        assertEquals(3, points.size());
        assertEquals(dosageTime, points.get(0).timestamp());
        assertEquals("DOSAGE", points.get(0).eventType());
        assertEquals(earlierEventTime, points.get(1).timestamp());
        assertEquals("Earlier event", points.get(1).description());
        assertEquals(laterEventTime, points.get(2).timestamp());
        assertEquals("Later event", points.get(2).description());
    }
}
