package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class DashboardServiceImplMutaGate6Test {

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type, long totalCount, long afterCount) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "countByPatientId":
                    return totalCount;
                case "countByPatientIdAndEventTimeAfter":
                    return afterCount;
                case "toString":
                    return "stub-" + type.getSimpleName();
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    void constructorWiresEventAndDosageRepositoriesToTheCorrectRoles() {
        MedicalEventRepository eventRepo = stub(MedicalEventRepository.class, 11L, 33L);
        MedicationDosageRepository dosageRepo = stub(MedicationDosageRepository.class, 22L, -1L);

        DashboardServiceImpl service = new DashboardServiceImpl(eventRepo, dosageRepo);

        long[] metrics = service.calculateKeyMetrics(UUID.randomUUID());

        // [0] total events from event repo, [1] total dosages from dosage repo, [2] recent events from event repo
        assertArrayEquals(new long[]{11L, 22L, 33L}, metrics);
    }
}
