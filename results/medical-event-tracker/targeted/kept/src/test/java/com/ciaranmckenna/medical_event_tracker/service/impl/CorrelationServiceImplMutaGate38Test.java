package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CorrelationServiceImplMutaGate38Test {

    private static final InvocationHandler EMPTY_HANDLER = (proxy, method, args) -> {
        Class<?> returnType = method.getReturnType();
        if (List.class.isAssignableFrom(returnType)) {
            return Collections.emptyList();
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == boolean.class) {
            return false;
        }
        if (returnType == double.class) {
            return 0.0;
        }
        return null;
    };

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, EMPTY_HANDLER);
    }

    @Test
    void generateMedicationCorrelationAnalysisRejectsNullIds() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                stub(MedicalEventRepository.class),
                stub(MedicationDosageRepository.class));

        IllegalArgumentException nullPatient = assertThrows(
                IllegalArgumentException.class,
                () -> service.generateMedicationCorrelationAnalysis(null, UUID.randomUUID()));
        assertEquals("Patient ID cannot be null", nullPatient.getMessage());

        IllegalArgumentException nullMedication = assertThrows(
                IllegalArgumentException.class,
                () -> service.generateMedicationCorrelationAnalysis(UUID.randomUUID(), null));
        assertEquals("Medication ID cannot be null", nullMedication.getMessage());
    }
}
