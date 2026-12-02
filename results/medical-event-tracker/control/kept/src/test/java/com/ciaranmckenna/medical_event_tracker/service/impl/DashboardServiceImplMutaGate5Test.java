package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardServiceImplMutaGate5Test {

    private static class Call {
        final String method;
        final Object[] args;

        Call(String method, Object[] args) {
            this.method = method;
            this.args = args;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type, List<Call> calls, long countByPatientId, long recentCount) {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if (name.equals("toString")) {
                return type.getSimpleName() + "Stub";
            }
            if (name.equals("hashCode")) {
                return System.identityHashCode(proxy);
            }
            if (name.equals("equals")) {
                return proxy == args[0];
            }
            calls.add(new Call(name, args));
            if (name.equals("countByPatientId")) {
                return countByPatientId;
            }
            if (name.equals("countByPatientIdAndEventTimeAfter")) {
                return recentCount;
            }
            throw new UnsupportedOperationException(name);
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    void calculateKeyMetricsReturnsEventsDosagesAndRecentInOrderUsingSevenDayCutoff() {
        UUID patientId = UUID.randomUUID();
        List<Call> eventCalls = new ArrayList<>();
        List<Call> dosageCalls = new ArrayList<>();

        MedicalEventRepository eventRepo = stub(MedicalEventRepository.class, eventCalls, 42L, 5L);
        MedicationDosageRepository dosageRepo = stub(MedicationDosageRepository.class, dosageCalls, 17L, -1L);

        DashboardServiceImpl service = new DashboardServiceImpl(eventRepo, dosageRepo);

        LocalDateTime before = LocalDateTime.now().minusDays(7);
        long[] metrics = service.calculateKeyMetrics(patientId);
        LocalDateTime after = LocalDateTime.now().minusDays(7);

        assertArrayEquals(new long[]{42L, 17L, 5L}, metrics);

        // Event repository: total count then recent count, both for the same patient
        assertEquals(2, eventCalls.size());
        assertEquals("countByPatientId", eventCalls.get(0).method);
        assertEquals(patientId, eventCalls.get(0).args[0]);
        assertEquals("countByPatientIdAndEventTimeAfter", eventCalls.get(1).method);
        assertEquals(patientId, eventCalls.get(1).args[0]);

        LocalDateTime cutoff = (LocalDateTime) eventCalls.get(1).args[1];
        assertFalse(cutoff.isBefore(before), "cutoff should not be earlier than 7 days before call start");
        assertFalse(cutoff.isAfter(after), "cutoff should not be later than 7 days before call end");

        // Dosage repository: only the total count for the patient
        assertEquals(1, dosageCalls.size());
        assertEquals("countByPatientId", dosageCalls.get(0).method);
        assertEquals(patientId, dosageCalls.get(0).args[0]);
        assertTrue(metrics.length == 3);
    }
}
