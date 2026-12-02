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
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate44Test {

    private static MedicalEvent event(MedicalEventCategory category) {
        MedicalEvent e = new MedicalEvent();
        e.setCategory(category);
        e.setSeverity(MedicalEventSeverity.MILD);
        return e;
    }

    @Test
    void symptomReductionCountsOnlySymptomEvents() {
        List<MedicalEvent> events = new ArrayList<>();
        events.add(event(MedicalEventCategory.SYMPTOM));
        events.add(event(MedicalEventCategory.MEDICATION));
        events.add(event(MedicalEventCategory.TEST));
        events.add(event(MedicalEventCategory.OBSERVATION));

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    return null;
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return new ArrayList<>();
                    }
                    return null;
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        LocalDateTime end = LocalDateTime.of(2024, 1, 8, 12, 0);
        LocalDateTime start = end.minusDays(7);

        MedicationImpactAnalysis result = service.generateMedicationImpactAnalysis(
                UUID.randomUUID(), UUID.randomUUID(), start, end);

        // 1 symptom of 4 events -> (1 - 1/4) * 100 = 75
        assertEquals(75.0, result.symptomReductionPercentage(), 0.0001);
    }
}
