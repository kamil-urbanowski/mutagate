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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate34Test {

    private MedicalEvent event(UUID patientId, LocalDateTime time) {
        MedicalEvent e = new MedicalEvent();
        e.setPatientId(patientId);
        e.setEventTime(time);
        e.setCategory(MedicalEventCategory.SYMPTOM);
        e.setSeverity(MedicalEventSeverity.MILD);
        return e;
    }

    @Test
    void impactAnalysisWeeklyTrendsContainEventsAndDosagesEntries() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime end = LocalDateTime.of(2024, 1, 10, 12, 0);
        LocalDateTime start = end.minusDays(5);

        List<MedicalEvent> events = new ArrayList<>();
        events.add(event(patientId, start.plusDays(1)));
        events.add(event(patientId, start.plusDays(2)));
        events.add(event(patientId, start.plusDays(3)));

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

        MedicationImpactAnalysis result =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        assertNotNull(result.weeklyTrends());
        assertEquals(2, result.weeklyTrends().size());
        assertEquals(List.of(3L), result.weeklyTrends().get("events"));
        assertEquals(List.of(0L), result.weeklyTrends().get("dosages"));
    }
}
