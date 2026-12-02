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

class CorrelationServiceImplMutaGate4Test {

    @Test
    void impactAnalysisReportsAverageEventsPerDay() {
        List<MedicalEvent> events = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            MedicalEvent event = new MedicalEvent();
            event.setCategory(MedicalEventCategory.OBSERVATION);
            event.setSeverity(MedicalEventSeverity.MILD);
            events.add(event);
        }

        MedicalEventRepository eventRepository = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepository = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return new ArrayList<>();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepository, dosageRepository);

        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 4, 0, 0);

        MedicationImpactAnalysis result = service.generateMedicationImpactAnalysis(
                UUID.randomUUID(), UUID.randomUUID(), start, end);

        // 6 events over 3 days = 2.0 events per day
        assertEquals(2.0, result.eventRatePercentage(), 0.0001);
    }
}
