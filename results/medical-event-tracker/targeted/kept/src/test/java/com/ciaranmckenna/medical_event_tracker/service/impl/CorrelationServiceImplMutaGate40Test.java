package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CorrelationServiceImplMutaGate40Test {

    private static <T> T emptyRepository(Class<T> type) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (List.class.isAssignableFrom(method.getReturnType())) {
                return List.of();
            }
            return null;
        };
        return type.cast(Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    @Test
    void impactAnalysisRejectsNullPatientAndMedicationIds() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                emptyRepository(MedicalEventRepository.class),
                emptyRepository(MedicationDosageRepository.class));

        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 10, 0, 0);

        IllegalArgumentException nullMedication = assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationImpactAnalysis(UUID.randomUUID(), null, start, end));
        assertEquals("Medication ID cannot be null", nullMedication.getMessage());

        IllegalArgumentException nullPatient = assertThrows(IllegalArgumentException.class,
                () -> service.generateMedicationImpactAnalysis(null, UUID.randomUUID(), start, end));
        assertEquals("Patient ID cannot be null", nullPatient.getMessage());

        assertNotNull(service.generateMedicationImpactAnalysis(
                UUID.randomUUID(), UUID.randomUUID(), start, end));
    }
}
