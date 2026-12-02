package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CorrelationServiceImplMutaGate37Test {

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type) {
        InvocationHandler handler = (proxy, method, args) -> {
            Class<?> rt = method.getReturnType();
            if (rt == java.util.List.class) {
                return new ArrayList<>();
            }
            if (rt == long.class) {
                return 0L;
            }
            if (rt == int.class) {
                return 0;
            }
            if (rt == boolean.class) {
                return false;
            }
            if (rt == double.class) {
                return 0.0;
            }
            return null;
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    void generateAllMedicationCorrelationsRejectsNullPatientId() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                stub(MedicalEventRepository.class),
                stub(MedicationDosageRepository.class));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.generateAllMedicationCorrelations(null));

        assertEquals("Patient ID cannot be null", ex.getMessage());
    }
}
