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

class CorrelationServiceImplMutaGate24Test {

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type, String methodName, Object result) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (proxy, method, args) -> method.getName().equals(methodName) ? result : null);
    }

    @Test
    void effectivenessUsesEventsDividedByDosages() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 8, 0, 0);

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
            e.setEventTime(start.plusHours(i));
            e.setCategory(MedicalEventCategory.OBSERVATION);
            e.setSeverity(MedicalEventSeverity.MILD);
            events.add(e);
        }

        MedicalEventRepository eventRepo = stub(
                MedicalEventRepository.class, "findByPatientIdAndEventTimeBetween", events);
        MedicationDosageRepository dosageRepo = stub(
                MedicationDosageRepository.class,
                "findByPatientIdAndMedicationIdAndAdministrationTimeBetween", dosages);

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        MedicationImpactAnalysis result =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        // 5 events / 2 dosages = 2.5 per dosage -> 1.0 - 0.25 = 0.75
        assertEquals(0.75, result.effectivenessScore(), 1e-9);
    }
}
