package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CorrelationServiceImplMutaGate41Test {

    @SuppressWarnings("unchecked")
    private static <T> T emptyRepository(Class<T> type) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[] {type},
                (proxy, method, args) -> {
                    if (List.class.isAssignableFrom(method.getReturnType())) {
                        return Collections.emptyList();
                    }
                    Class<?> rt = method.getReturnType();
                    if (rt == long.class) return 0L;
                    if (rt == int.class) return 0;
                    if (rt == boolean.class) return false;
                    if (rt == double.class) return 0.0;
                    return null;
                });
    }

    @Test
    void impactAnalysisRejectsStartDateAfterEndDate() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                emptyRepository(MedicalEventRepository.class),
                emptyRepository(MedicationDosageRepository.class));

        LocalDateTime start = LocalDateTime.of(2024, 5, 10, 12, 0);
        LocalDateTime end = LocalDateTime.of(2024, 5, 1, 12, 0);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationImpactAnalysis(
                        UUID.randomUUID(), UUID.randomUUID(), start, end));

        assertEquals("Start date must be before end date", ex.getMessage());
    }
}
