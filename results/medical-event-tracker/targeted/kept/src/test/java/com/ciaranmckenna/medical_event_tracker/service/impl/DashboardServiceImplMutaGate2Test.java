package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.DashboardSummary;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardServiceImplMutaGate2Test {

    private static final InvocationHandler DEFAULT_HANDLER = (proxy, method, args) -> {
        Class<?> type = method.getReturnType();
        if (type == long.class) {
            return 0L;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == boolean.class) {
            return false;
        }
        if (List.class.isAssignableFrom(type)) {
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
    void generatesExactlyEightWeeklySummaries() {
        DashboardServiceImpl service = new DashboardServiceImpl(
                stub(MedicalEventRepository.class),
                stub(MedicationDosageRepository.class));

        UUID patientId = UUID.randomUUID();
        Map<String, DashboardSummary> result = service.generateWeeklySummaries(patientId);

        assertEquals(8, result.size());
        List<String> keys = new ArrayList<>(result.keySet());
        for (int i = 0; i < 8; i++) {
            assertEquals("Week " + (i + 1), keys.get(i));
        }
        assertTrue(result.containsKey("Week 8"));
        assertFalse(result.containsKey("Week 9"));
    }
}
