package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationImpactAnalysis;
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
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CorrelationServiceImplMutaGate1Test {

    private final List<Object[]> dosageCalls = new ArrayList<>();
    private final List<Object[]> eventCalls = new ArrayList<>();

    private MedicalEvent event(UUID patientId, MedicalEventCategory category) {
        MedicalEvent e = new MedicalEvent();
        e.setPatientId(patientId);
        e.setCategory(category);
        e.setSeverity(MedicalEventSeverity.MILD);
        return e;
    }

    private MedicationDosage dosage(UUID patientId, UUID medicationId) {
        MedicationDosage d = new MedicationDosage();
        d.setPatientId(patientId);
        d.setMedicationId(medicationId);
        return d;
    }

    @Test
    void impactAnalysisComputesMetricsFromRepositoryData() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 4, 0, 0);

        List<MedicationDosage> dosages = List.of(
                dosage(patientId, medicationId), dosage(patientId, medicationId));
        List<MedicalEvent> events = List.of(
                event(patientId, MedicalEventCategory.SYMPTOM),
                event(patientId, MedicalEventCategory.SYMPTOM),
                event(patientId, MedicalEventCategory.ADVERSE_REACTION),
                event(patientId, MedicalEventCategory.MEDICATION));

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return method.getName().equals("hashCode") ? 1
                                : method.getName().equals("equals") ? proxy == args[0]
                                : "dosageRepoProxy";
                    }
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        dosageCalls.add(args);
                        return dosages;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return method.getName().equals("hashCode") ? 2
                                : method.getName().equals("equals") ? proxy == args[0]
                                : "eventRepoProxy";
                    }
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        eventCalls.add(args);
                        return events;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        MedicationImpactAnalysis result =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        assertEquals(1, dosageCalls.size());
        assertEquals(patientId, dosageCalls.get(0)[0]);
        assertEquals(medicationId, dosageCalls.get(0)[1]);
        assertEquals(start, dosageCalls.get(0)[2]);
        assertEquals(end, dosageCalls.get(0)[3]);
        assertEquals(1, eventCalls.size());
        assertEquals(patientId, eventCalls.get(0)[0]);
        assertEquals(start, eventCalls.get(0)[1]);
        assertEquals(end, eventCalls.get(0)[2]);

        assertEquals(medicationId, result.medicationId());
        assertEquals(patientId, result.patientId());
        assertEquals("Medication Impact Analysis", result.medicationName());
        assertEquals(start, result.analysisPeriodStart());
        assertEquals(end, result.analysisPeriodEnd());
        assertEquals(2L, result.totalDosages());
        assertEquals(4L, result.eventsWithin24Hours());
        assertEquals(4.0 / 3.0, result.eventRatePercentage(), 1e-9);
        assertEquals(2L, result.symptomEvents());
        assertEquals(1L, result.adverseReactionEvents());
        assertEquals(50.0, result.symptomReductionPercentage(), 1e-9);
        assertEquals(0.8, result.effectivenessScore(), 1e-9);
        assertEquals(List.of(4L), result.weeklyTrends().get("events"));
        assertEquals(List.of(0L), result.weeklyTrends().get("dosages"));
        assertEquals(2, result.weeklyTrends().size());
        assertNotNull(result.analysisGeneratedAt());
    }
}
