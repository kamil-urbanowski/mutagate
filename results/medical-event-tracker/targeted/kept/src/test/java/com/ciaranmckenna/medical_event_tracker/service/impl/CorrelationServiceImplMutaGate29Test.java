package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationImpactAnalysis;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate29Test {

    private static MedicalEvent event(UUID patientId, LocalDateTime time, MedicalEventCategory category) {
        MedicalEvent e = new MedicalEvent();
        e.setPatientId(patientId);
        e.setEventTime(time);
        e.setCategory(category);
        e.setSeverity(MedicalEventSeverity.MILD);
        return e;
    }

    @Test
    void symptomReductionIsComputedAsOneMinusSymptomRatioTimesHundred() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 8, 0, 0);

        List<MedicalEvent> events = new ArrayList<>();
        events.add(event(patientId, start.plusDays(1), MedicalEventCategory.SYMPTOM));
        events.add(event(patientId, start.plusDays(2), MedicalEventCategory.OBSERVATION));
        events.add(event(patientId, start.plusDays(3), MedicalEventCategory.TEST));
        events.add(event(patientId, start.plusDays(4), MedicalEventCategory.APPOINTMENT));

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    if (method.getReturnType() == List.class) {
                        return Collections.emptyList();
                    }
                    return null;
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getReturnType() == List.class) {
                        return Collections.emptyList();
                    }
                    return null;
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        MedicationImpactAnalysis analysis =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        assertEquals(75.0, analysis.symptomReductionPercentage(), 1e-9);
    }
}
