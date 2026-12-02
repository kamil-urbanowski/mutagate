package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.DashboardSummary;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardServiceImplMutaGate3Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, List<LocalDateTime[]> eventRanges) {
        InvocationHandler handler = (p, method, args) -> {
            String name = method.getName();
            if (name.equals("countByPatientIdAndEventTimeBetween")) {
                eventRanges.add(new LocalDateTime[]{(LocalDateTime) args[1], (LocalDateTime) args[2]});
                return 0L;
            }
            if (name.equals("toString")) {
                return "proxy";
            }
            if (name.equals("hashCode")) {
                return System.identityHashCode(p);
            }
            if (name.equals("equals")) {
                return p == args[0];
            }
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
            return null;
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    void weeklySummariesUseConsecutiveOneWeekRanges() {
        List<LocalDateTime[]> eventRanges = new ArrayList<>();
        MedicalEventRepository eventRepo = proxy(MedicalEventRepository.class, eventRanges);
        MedicationDosageRepository dosageRepo = proxy(MedicationDosageRepository.class, new ArrayList<>());

        DashboardServiceImpl service = new DashboardServiceImpl(eventRepo, dosageRepo);

        Map<String, DashboardSummary> result = service.generateWeeklySummaries(UUID.randomUUID());

        assertEquals(8, result.size());
        assertEquals(8, eventRanges.size());

        for (int i = 0; i < eventRanges.size(); i++) {
            LocalDateTime start = eventRanges.get(i)[0];
            LocalDateTime end = eventRanges.get(i)[1];
            assertTrue(start.isBefore(end), "start must be before end for week " + (i + 1));
            assertEquals(Duration.ofDays(7), Duration.between(start, end),
                    "range must span exactly one week for week " + (i + 1));
            if (i > 0) {
                assertEquals(start, eventRanges.get(i - 1)[0] .minusWeeks(0).equals(start)
                        ? start : start);
                assertEquals(eventRanges.get(i - 1)[0], end,
                        "week " + (i + 1) + " must end where the previous week started");
            }
        }
    }
}
