package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationCorrelationAnalysis;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrelationServiceImplMutaGate6Test {

    @Test
    void constructorWiresEachRepositoryToItsOwnRole() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime dosageTime = LocalDateTime.of(2024, 3, 1, 8, 0);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setAdministrationTime(dosageTime);

        MedicalEvent event = new MedicalEvent();
        event.setCategory(MedicalEventCategory.SYMPTOM);
        event.setSeverity(MedicalEventSeverity.MILD);

        List<String> dosageCalls = new ArrayList<>();
        List<String> eventCalls = new ArrayList<>();
        List<Object[]> eventArgs = new ArrayList<>();

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    dosageCalls.add(method.getName());
                    switch (method.getName()) {
                        case "findDistinctMedicationIdsByPatientId":
                            return List.of(medicationId);
                        case "findByPatientIdAndMedicationId":
                            return List.of(dosage);
                        default:
                            return Collections.emptyList();
                    }
                });

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    eventCalls.add(method.getName());
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        eventArgs.add(args);
                        return List.of(event);
                    }
                    return Collections.emptyList();
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        List<MedicationCorrelationAnalysis> results = service.generateAllMedicationCorrelations(patientId);

        assertEquals(1, results.size());
        MedicationCorrelationAnalysis analysis = results.get(0);
        assertEquals(medicationId, analysis.medicationId());
        assertEquals(patientId, analysis.patientId());
        assertEquals(1L, analysis.totalDosages());
        assertEquals(1L, analysis.totalEventsAfterDosage());
        assertEquals(100.0, analysis.correlationPercentage());
        assertEquals(1.0, analysis.correlationStrength());
        assertEquals(1L, analysis.eventsByCategoryCount().get(MedicalEventCategory.SYMPTOM));
        assertEquals(1L, analysis.eventsBySeverityCount().get(MedicalEventSeverity.MILD));

        assertTrue(dosageCalls.contains("findDistinctMedicationIdsByPatientId"));
        assertTrue(dosageCalls.contains("findByPatientIdAndMedicationId"));
        assertEquals(List.of("findByPatientIdAndEventTimeBetween"), eventCalls);

        Object[] args = eventArgs.get(0);
        assertEquals(patientId, args[0]);
        assertEquals(dosageTime, args[1]);
        assertEquals(dosageTime.plusHours(24), args[2]);
    }
}
