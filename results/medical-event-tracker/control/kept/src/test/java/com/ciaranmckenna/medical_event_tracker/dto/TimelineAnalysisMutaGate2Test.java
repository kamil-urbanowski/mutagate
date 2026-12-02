package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TimelineAnalysisMutaGate2Test {

    @Test
    void getEventPoints_returnsOnlyEventPointsInOriginalOrder() {
        LocalDateTime base = LocalDateTime.of(2024, 1, 10, 12, 0);

        TimelineDataPoint event1 = new TimelineDataPoint(
                base.plusHours(5), "EVENT", "Late headache", null, null,
                MedicalEventSeverity.MILD, new BigDecimal("23.0"));
        TimelineDataPoint dosage1 = new TimelineDataPoint(
                base.plusHours(1), "DOSAGE", "Morning dose", new BigDecimal("500"), "mg",
                null, null);
        TimelineDataPoint event2 = new TimelineDataPoint(
                base.plusHours(2), "EVENT", "Early nausea", null, null,
                MedicalEventSeverity.MODERATE, null);
        TimelineDataPoint dosage2 = new TimelineDataPoint(
                base.plusHours(3), "DOSAGE", "Evening dose", new BigDecimal("250"), "mg",
                null, null);

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                base.minusDays(1),
                base.plusDays(1),
                List.of(event1, dosage1, event2, dosage2),
                base);

        List<TimelineDataPoint> result = timeline.getEventPoints();

        assertEquals(2, result.size());
        assertSame(event1, result.get(0));
        assertSame(event2, result.get(1));
    }
}
