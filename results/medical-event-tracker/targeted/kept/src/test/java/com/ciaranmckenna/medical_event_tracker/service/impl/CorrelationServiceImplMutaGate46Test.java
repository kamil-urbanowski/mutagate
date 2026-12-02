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

class CorrelationServiceImplMutaGate46Test {

    private static MedicalEvent event(UUID patientId, LocalDateTime time, MedicalEventCategory category) {
        MedicalEvent e = new MedicalEvent();
        e.setPatientId(patientId);
        e.setEventTime(time);
        e.setCategory(category);
        e.setSeverity(MedicalEventSeverity.MILD);
        return e;
    }

    @Test
    void countsOnlyAdverseReactionEvents() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime end = LocalDateTime.of(2024, 1, 10, 12, 0);
        LocalDateTime start = end.minusDays(5);

        List<MedicalEvent> events = new ArrayList<>();
        events.add(event(patientId, start.plusDays(1), MedicalEventCategory.ADVERSE_REACTION));
        events.add(event(patientId, start.plusDays(2), MedicalEventCategory.SYMPTOM));
        events.add(event(patientId, start.plusDays(3), MedicalEventCategory.SYMPTOM));
        events.add(event(patientId, start.plusDays(4), MedicalEventCategory.OBSERVATION));

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    if (method.getName().equals("toString")) {
                        return "eventRepoStub";
                    }
                    if (method.getName().equals("hashCode")) {
                        return 1;
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals(
                            "findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return Collections.emptyList();
                    }
                    if (method.getName().equals("toString")) {
                        return "dosageRepoStub";
                    }
                    if (method.getName().equals("hashCode")) {
                        return 2;
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        MedicationImpactAnalysis result =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        assertEquals(Long.valueOf(1L), result.adverseReactionEvents());
        assertEquals(Long.valueOf(2L), result.symptomEvents());
    }
}
