package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate4Test {

    @Test
    void calculateTimelineStatistics_countsTypesAndComputesTimeSpanFromFirstAndLast() {
        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> null);
        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> null);
        TimelineServiceImpl service = new TimelineServiceImpl(eventRepo, dosageRepo);

        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 12, 0);

        // Empty list: no timeSpanDays key, zero counts
        Map<String, Object> empty = service.calculateTimelineStatistics(new ArrayList<>());
        assertEquals(0, empty.get("totalDataPoints"));
        assertEquals(0L, empty.get("medicalEvents"));
        assertEquals(0L, empty.get("medicationDosages"));
        assertFalse(empty.containsKey("timeSpanDays"));

        // Mixed list with an unknown type that is counted only in total
        List<TimelineDataPoint> points = new ArrayList<>();
        points.add(new TimelineDataPoint(base, "EVENT", "e1", null, null, null, null));
        points.add(new TimelineDataPoint(base.plusDays(2), "DOSAGE", "d1", new BigDecimal("5"), "mg", null, null));
        points.add(new TimelineDataPoint(base.plusDays(3), "DOSAGE", "d2", new BigDecimal("5"), "mg", null, null));
        points.add(new TimelineDataPoint(base.plusDays(4), "OTHER", "o1", null, null, null, null));
        points.add(new TimelineDataPoint(base.plusDays(10).plusHours(23), "EVENT", "e2", null, null, null, null));

        Map<String, Object> stats = service.calculateTimelineStatistics(points);

        assertEquals(5, stats.get("totalDataPoints"));
        assertEquals(2L, stats.get("medicalEvents"));
        assertEquals(2L, stats.get("medicationDosages"));
        // 10 days 23 hours between first and last -> truncated to 10 whole days
        assertEquals(10L, stats.get("timeSpanDays"));
        assertTrue(stats.containsKey("timeSpanDays"));
        assertEquals(4, stats.size());

        // Single data point: span is zero days but key is present
        List<TimelineDataPoint> single = new ArrayList<>();
        single.add(new TimelineDataPoint(base, "EVENT", "only", null, null, null, null));
        Map<String, Object> singleStats = service.calculateTimelineStatistics(single);
        assertEquals(1, singleStats.get("totalDataPoints"));
        assertEquals(1L, singleStats.get("medicalEvents"));
        assertEquals(0L, singleStats.get("medicationDosages"));
        assertEquals(0L, singleStats.get("timeSpanDays"));
    }
}
