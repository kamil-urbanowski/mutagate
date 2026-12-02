package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DashboardServiceImplMutaGate5Test {

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (proxy, method, args) -> {
                    Class<?> rt = method.getReturnType();
                    if (rt == long.class) {
                        return 0L;
                    }
                    if (rt == int.class) {
                        return 0;
                    }
                    if (rt == boolean.class) {
                        return false;
                    }
                    if (List.class.isAssignableFrom(rt)) {
                        return Collections.emptyList();
                    }
                    return null;
                });
    }

    @Test
    void generateWeeklySummariesRejectsNullPatientId() {
        DashboardServiceImpl service = new DashboardServiceImpl(
                stub(MedicalEventRepository.class),
                stub(MedicationDosageRepository.class));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.generateWeeklySummaries(null));

        assertEquals("Patient ID cannot be null", ex.getMessage());
    }
}
