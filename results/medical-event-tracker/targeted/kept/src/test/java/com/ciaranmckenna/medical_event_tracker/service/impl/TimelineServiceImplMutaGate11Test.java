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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TimelineServiceImplMutaGate11Test {

    @Test
    void generateMedicationTimeline_includesEventDataPoints() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 0, 0);

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setMedicationId(medicationId);
        event.setEventTime(LocalDateTime.of(2024, 1, 10, 8, 0));
        event.setTitle("Headache");
        event.setSeverity(MedicalEventSeverity.MODERATE);
        event.setCategory(MedicalEventCategory.SYMPTOM);
        event.setWeightKg(new BigDecimal("70.5"));
        event.setHeightCm(new BigDecimal("175.0"));

        MedicalEventRepository eventRepo = (MedicalEventRepository) java.lang.reflect.Proxy.newProxyInstance(
                MedicalEventRepository.class.getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndEventTimeBetween")) {
                        List<MedicalEvent> list = new ArrayList<>();
                        list.add(event);
                        return list;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) java.lang.reflect.Proxy.newProxyInstance(
                MedicationDosageRepository.class.getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return new ArrayList<MedicationDosage>();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        TimelineServiceImpl service = new TimelineServiceImpl(eventRepo, dosageRepo);

        TimelineAnalysis analysis = service.generateMedicationTimeline(patientId, medicationId, start, end);

        assertNotNull(analysis);
        assertEquals(1, analysis.dataPoints().size());
        TimelineDataPoint point = analysis.dataPoints().get(0);
        assertEquals("EVENT", point.eventType());
        assertEquals("Headache", point.description());
        assertEquals(MedicalEventSeverity.MODERATE, point.severity());
        assertEquals(0, new BigDecimal("23.0").compareTo(point.bmi()));
    }
}
