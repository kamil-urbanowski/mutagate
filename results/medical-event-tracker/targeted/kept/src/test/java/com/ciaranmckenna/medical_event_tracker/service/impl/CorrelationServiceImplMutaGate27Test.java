package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationImpactAnalysis;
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

class CorrelationServiceImplMutaGate27Test {

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type, List<?> dosageResult) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (proxy, method, args) -> {
                    if (method.getName().equals(
                            "findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return dosageResult;
                    }
                    if (List.class.isAssignableFrom(method.getReturnType())) {
                        return new ArrayList<>();
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    if (method.getName().equals("toString")) {
                        return "stub";
                    }
                    return null;
                });
    }

    @Test
    void effectivenessIsFullWhenDosagesExistAndNoEvents() {
        List<MedicationDosage> dosages = new ArrayList<>();
        dosages.add(new MedicationDosage());

        MedicalEventRepository eventRepo = stub(MedicalEventRepository.class, new ArrayList<>());
        MedicationDosageRepository dosageRepo = stub(MedicationDosageRepository.class, dosages);

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 2, 0, 0);

        MedicationImpactAnalysis result = service.generateMedicationImpactAnalysis(
                UUID.randomUUID(), UUID.randomUUID(), start, end);

        assertEquals(1L, result.totalDosages());
        assertEquals(1.0, result.effectivenessScore(), 1e-9);
    }
}
