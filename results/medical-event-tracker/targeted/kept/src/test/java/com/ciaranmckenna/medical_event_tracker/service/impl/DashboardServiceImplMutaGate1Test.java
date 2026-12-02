package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DashboardServiceImplMutaGate1Test {

    private static final InvocationHandler DEFAULT_HANDLER = (proxy, method, args) -> {
        Class<?> returnType = method.getReturnType();
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == boolean.class) {
            return false;
        }
        if (List.class.isAssignableFrom(returnType)) {
            return Collections.emptyList();
        }
        return null;
    };

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[]{type}, DEFAULT_HANDLER);
    }

    @Test
    void generateDashboardSummaryRejectsNullPatientId() {
        DashboardServiceImpl service = new DashboardServiceImpl(
                stub(MedicalEventRepository.class),
                stub(MedicationDosageRepository.class));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.generateDashboardSummary(null));

        assertEquals("Patient ID cannot be null", ex.getMessage());
    }
}
