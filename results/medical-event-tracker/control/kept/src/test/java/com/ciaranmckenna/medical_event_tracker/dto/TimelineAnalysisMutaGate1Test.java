package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TimelineAnalysisMutaGate1Test {

    @Test
    void getDosagePoints_returnsOnlyDosagesInOriginalOrderWithoutAlteringSource() {
        LocalDateTime base = LocalDateTime.of(2024, 1, 10, 12, 0);

        TimelineDataPoint dosageLate = new TimelineDataPoint(
                base.plusHours(5), "DOSAGE", "Late dose",
                new BigDecimal("200"), "mg", null, null);
        TimelineDataPoint event1 = new TimelineDataPoint(
                base.plusHours(3), "EVENT", "Headache",
                null, null, MedicalEventSeverity.MILD, new BigDecimal("22.0"));
        TimelineDataPoint dosageEarly = new TimelineDataPoint(
                base.plusHours(1), "DOSAGE", "Early dose",
                new BigDecimal("100"), "mg", null, null);
        TimelineDataPoint event2 = new TimelineDataPoint(
                base.plusHours(2), "EVENT", "Nausea",
                null, null, MedicalEventSeverity.MODERATE, null);

        List<TimelineDataPoint> source = List.of(dosageLate, event1, dosageEarly, event2);

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(), base.minusDays(1), base.plusDays(1), source, base);

        List<TimelineDataPoint> result = timeline.getDosagePoints();

        assertEquals(2, result.size());
        // original (non-chronological) order is preserved
        assertSame(dosageLate, result.get(0));
        assertSame(dosageEarly, result.get(1));

        // source list is untouched
        assertEquals(4, timeline.dataPoints().size());
        assertEquals(2, timeline.getTotalDosages());
    }
}
