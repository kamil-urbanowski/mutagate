package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.DashboardSummary;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardServiceImplMutaGate1Test {

    private final List<UUID> seenPatientIds = new ArrayList<>();
    private LocalDateTime capturedCutoff;

    @Test
    void generateDashboardSummaryMapsRepositoryResultsIntoSummary() {
        UUID patientId = UUID.randomUUID();

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "countByPatientId":
                            seenPatientIds.add((UUID) args[0]);
                            return 11L;
                        case "countByPatientIdAndEventTimeAfter":
                            seenPatientIds.add((UUID) args[0]);
                            capturedCutoff = (LocalDateTime) args[1];
                            return 3L;
                        case "countByPatientIdGroupByCategory": {
                            seenPatientIds.add((UUID) args[0]);
                            List<Object[]> rows = new ArrayList<>();
                            rows.add(new Object[]{MedicalEventCategory.SYMPTOM, 4L});
                            rows.add(new Object[]{MedicalEventCategory.TEST, 7L});
                            return rows;
                        }
                        case "countByPatientIdGroupBySeverity": {
                            seenPatientIds.add((UUID) args[0]);
                            List<Object[]> rows = new ArrayList<>();
                            rows.add(new Object[]{MedicalEventSeverity.MILD, 6L});
                            rows.add(new Object[]{MedicalEventSeverity.CRITICAL, 5L});
                            return rows;
                        }
                        case "toString":
                            return "eventRepoStub";
                        case "hashCode":
                            return 1;
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "countByPatientId":
                            seenPatientIds.add((UUID) args[0]);
                            return 22L;
                        case "toString":
                            return "dosageRepoStub";
                        case "hashCode":
                            return 2;
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        DashboardServiceImpl service = new DashboardServiceImpl(eventRepo, dosageRepo);

        LocalDateTime before = LocalDateTime.now();
        DashboardSummary summary = service.generateDashboardSummary(patientId);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(patientId, summary.patientId());
        assertEquals(Long.valueOf(11L), summary.totalEvents());
        assertEquals(Long.valueOf(22L), summary.totalDosages());
        assertEquals(Long.valueOf(3L), summary.recentEventsLast7Days());

        Map<MedicalEventCategory, Long> byCategory = summary.eventsByCategory();
        assertEquals(2, byCategory.size());
        assertEquals(Long.valueOf(4L), byCategory.get(MedicalEventCategory.SYMPTOM));
        assertEquals(Long.valueOf(7L), byCategory.get(MedicalEventCategory.TEST));

        Map<MedicalEventSeverity, Long> bySeverity = summary.eventsBySeverity();
        assertEquals(2, bySeverity.size());
        assertEquals(Long.valueOf(6L), bySeverity.get(MedicalEventSeverity.MILD));
        assertEquals(Long.valueOf(5L), bySeverity.get(MedicalEventSeverity.CRITICAL));

        // Generation timestamp is "now"
        assertFalse(summary.generatedAt().isBefore(before));
        assertFalse(summary.generatedAt().isAfter(after));

        // Recent events cutoff is 7 days back
        assertFalse(capturedCutoff.isBefore(before.minusDays(7)));
        assertFalse(capturedCutoff.isAfter(after.minusDays(7)));

        // Every repository call used the supplied patient id
        assertFalse(seenPatientIds.isEmpty());
        for (UUID seen : seenPatientIds) {
            assertEquals(patientId, seen);
        }
        assertTrue(seenPatientIds.size() >= 5);

        // Null patient id is rejected
        assertThrows(IllegalArgumentException.class, () -> service.generateDashboardSummary(null));
    }
}
