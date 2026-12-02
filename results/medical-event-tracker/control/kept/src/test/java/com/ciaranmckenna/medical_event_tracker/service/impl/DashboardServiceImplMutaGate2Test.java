package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.DashboardSummary;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardServiceImplMutaGate2Test {

    private static final class Call {
        final UUID patientId;
        final LocalDateTime start;
        final LocalDateTime end;

        Call(UUID patientId, LocalDateTime start, LocalDateTime end) {
            this.patientId = patientId;
            this.start = start;
            this.end = end;
        }
    }

    @Test
    void generateWeeklySummaries_buildsEightContiguousWeeklyWindowsInOrder() {
        List<Call> eventCalls = new ArrayList<>();
        List<Call> dosageCalls = new ArrayList<>();

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("countByPatientIdAndEventTimeBetween")) {
                        eventCalls.add(new Call((UUID) args[0], (LocalDateTime) args[1], (LocalDateTime) args[2]));
                        return 100L + eventCalls.size() - 1;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("countByPatientIdAndAdministrationTimeBetween")) {
                        dosageCalls.add(new Call((UUID) args[0], (LocalDateTime) args[1], (LocalDateTime) args[2]));
                        return 200L + dosageCalls.size() - 1;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DashboardServiceImpl service = new DashboardServiceImpl(eventRepo, dosageRepo);
        UUID patientId = UUID.randomUUID();

        LocalDateTime before = LocalDateTime.now();
        Map<String, DashboardSummary> result = service.generateWeeklySummaries(patientId);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(8, result.size());
        assertEquals(8, eventCalls.size());
        assertEquals(8, dosageCalls.size());

        List<String> keys = new ArrayList<>(result.keySet());
        for (int i = 0; i < 8; i++) {
            assertEquals("Week " + (i + 1), keys.get(i));
        }

        // First window ends at "now"
        Call first = eventCalls.get(0);
        assertFalse(first.end.isBefore(before));
        assertFalse(first.end.isAfter(after));

        for (int i = 0; i < 8; i++) {
            Call ec = eventCalls.get(i);
            Call dc = dosageCalls.get(i);

            assertEquals(patientId, ec.patientId);
            assertEquals(patientId, dc.patientId);

            // each window is exactly one week long
            assertEquals(ec.end.minusWeeks(1), ec.start);
            // dosage window matches event window
            assertEquals(ec.start, dc.start);
            assertEquals(ec.end, dc.end);

            // windows are contiguous going back in time
            if (i > 0) {
                assertEquals(eventCalls.get(i - 1).start, ec.end);
            }

            DashboardSummary summary = result.get("Week " + (i + 1));
            assertEquals(patientId, summary.patientId());
            assertEquals(100L + i, summary.totalEvents());
            assertEquals(200L + i, summary.totalDosages());
            assertEquals(100L + i, summary.recentEventsLast7Days());
            assertTrue(summary.eventsByCategory().isEmpty());
            assertTrue(summary.eventsBySeverity().isEmpty());
        }
    }
}
