package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.DashboardSummary;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DashboardServiceImplMutaGate4Test {

    private static final InvocationHandler ZERO_HANDLER = (proxy, method, args) -> {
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
        return null;
    };

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, ZERO_HANDLER);
    }

    @Test
    void weeklySummariesAreKeyedWeekOneThroughWeekEightInOrder() {
        DashboardServiceImpl service = new DashboardServiceImpl(
                stub(MedicalEventRepository.class),
                stub(MedicationDosageRepository.class));

        Map<String, DashboardSummary> result = service.generateWeeklySummaries(UUID.randomUUID());

        List<String> expectedKeys = Arrays.asList(
                "Week 1", "Week 2", "Week 3", "Week 4",
                "Week 5", "Week 6", "Week 7", "Week 8");
        assertEquals(expectedKeys, new ArrayList<>(result.keySet()));
        for (DashboardSummary summary : result.values()) {
            assertNotNull(summary);
        }
    }
}
