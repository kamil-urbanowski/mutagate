package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationCorrelationAnalysis;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrelationServiceImplMutaGate39Test {

    @SuppressWarnings("unchecked")
    private static <T> T emptyListRepository(Class<T> type) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getReturnType().equals(java.util.List.class)) {
                return Collections.emptyList();
            }
            throw new UnsupportedOperationException(method.getName());
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }

    @Test
    void emptyDosagesReturnsEmptyAnalysis() {
        MedicalEventRepository eventRepository = emptyListRepository(MedicalEventRepository.class);
        MedicationDosageRepository dosageRepository = emptyListRepository(MedicationDosageRepository.class);
        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepository, dosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        MedicationCorrelationAnalysis result =
                service.generateMedicationCorrelationAnalysis(patientId, medicationId);

        assertNotNull(result);
        assertEquals(medicationId, result.medicationId());
        assertEquals(patientId, result.patientId());
        assertEquals("Unknown Medication", result.medicationName());
        assertEquals(0L, result.totalDosages());
        assertEquals(0L, result.totalEventsAfterDosage());
        assertEquals(0.0, result.correlationPercentage());
        assertEquals(0.0, result.correlationStrength());
        assertTrue(result.eventsByCategoryCount().isEmpty());
        assertTrue(result.eventsBySeverityCount().isEmpty());
        assertNotNull(result.analysisGeneratedAt());
    }
}
