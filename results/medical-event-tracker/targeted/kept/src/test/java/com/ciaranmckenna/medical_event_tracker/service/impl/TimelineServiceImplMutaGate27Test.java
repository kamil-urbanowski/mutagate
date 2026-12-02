package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate27Test {

    @Test
    void calculateTimelineStatistics_countsEventsAndDosagesSeparately() {
        TimelineServiceImpl service = new TimelineServiceImpl(
                (MedicalEventRepository) null, (MedicationDosageRepository) null);

        LocalDateTime base = LocalDateTime.of(2026, 1, 1, 10, 0);
        List<TimelineDataPoint> points = List.of(
                new TimelineDataPoint(base, "EVENT", "e1", null, null, null, null),
                new TimelineDataPoint(base.plusHours(1), "EVENT", "e2", null, null, null, null),
                new TimelineDataPoint(base.plusHours(2), "EVENT", "e3", null, null, null, null),
                new TimelineDataPoint(base.plusHours(3), "DOSAGE", "d1", null, "mg", null, null)
        );

        Map<String, Object> stats = service.calculateTimelineStatistics(points);

        assertEquals(4, stats.get("totalDataPoints"));
        assertEquals(3L, stats.get("medicalEvents"));
        assertEquals(1L, stats.get("medicationDosages"));
    }
}
