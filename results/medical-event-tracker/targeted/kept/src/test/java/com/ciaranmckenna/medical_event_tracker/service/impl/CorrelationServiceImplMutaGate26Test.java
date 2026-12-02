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
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate26Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, List<?> dosages, List<?> events) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (p, method, args) -> {
                    String name = method.getName();
                    if (name.equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return dosages;
                    }
                    if (name.equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    if (name.equals("toString")) {
                        return "proxy";
                    }
                    if (name.equals("hashCode")) {
                        return System.identityHashCode(p);
                    }
                    if (name.equals("equals")) {
                        return p == args[0];
                    }
                    return Collections.emptyList();
                });
    }

    @Test
    void effectivenessScoreIsOneMinusEventsPerDosageOverTen() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 11, 0, 0);

        List<MedicationDosage> dosages = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            MedicationDosage d = new MedicationDosage();
            d.setPatientId(patientId);
            d.setMedicationId(medicationId);
            d.setAdministrationTime(start.plusDays(i));
            dosages.add(d);
        }

        List<MedicalEvent> events = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            MedicalEvent e = new MedicalEvent();
            e.setPatientId(patientId);
            e.setEventTime(start.plusDays(i));
            e.setCategory(MedicalEventCategory.OBSERVATION);
            e.setSeverity(MedicalEventSeverity.MILD);
            events.add(e);
        }

        CorrelationServiceImpl service = new CorrelationServiceImpl(
                proxy(MedicalEventRepository.class, dosages, events),
                proxy(MedicationDosageRepository.class, dosages, events));

        MedicationImpactAnalysis result =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        // 5 events / 2 dosages = 2.5 per dosage -> 1.0 - 0.25 = 0.75
        assertEquals(0.75, result.effectivenessScore(), 1e-9);
    }
}
