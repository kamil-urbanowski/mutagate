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

class CorrelationServiceImplMutaGate45Test {

    private static MedicalEvent event(UUID patientId, LocalDateTime time, MedicalEventCategory category) {
        MedicalEvent e = new MedicalEvent();
        e.setPatientId(patientId);
        e.setEventTime(time);
        e.setTitle("t");
        e.setSeverity(MedicalEventSeverity.MILD);
        e.setCategory(category);
        return e;
    }

    @Test
    void symptomEventsCountOnlyCountsSymptomCategory() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 8, 0, 0);

        List<MedicalEvent> events = new ArrayList<>();
        events.add(event(patientId, start.plusDays(1), MedicalEventCategory.SYMPTOM));
        events.add(event(patientId, start.plusDays(2), MedicalEventCategory.MEDICATION));
        events.add(event(patientId, start.plusDays(3), MedicalEventCategory.ADVERSE_REACTION));

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return new ArrayList<MedicationDosage>();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        MedicationImpactAnalysis result =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        assertEquals(1L, result.symptomEvents());
        assertEquals(1L, result.adverseReactionEvents());
    }
}
