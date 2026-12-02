package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineAnalysisMutaGate5Test {

    @Test
    void getTotalDosages_countsOnlyDosagePointsInMixedTimeline() {
        LocalDateTime now = LocalDateTime.now();

        List<TimelineDataPoint> dataPoints = List.of(
                new TimelineDataPoint(now.minusHours(1), "DOSAGE", "Dose A",
                        new BigDecimal("500"), "mg", null, null),
                new TimelineDataPoint(now.minusHours(2), "EVENT", "Headache",
                        null, null, MedicalEventSeverity.MILD, new BigDecimal("23.0")),
                new TimelineDataPoint(now.minusHours(3), "DOSAGE", "Dose B",
                        new BigDecimal("250"), "mg", null, null),
                new TimelineDataPoint(now.minusHours(4), "EVENT", "Nausea",
                        null, null, MedicalEventSeverity.MODERATE, null),
                new TimelineDataPoint(now.minusHours(5), "DOSAGE", "Dose C",
                        new BigDecimal("100"), "mg", null, null)
        );

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                dataPoints,
                now
        );

        assertEquals(3L, timeline.getTotalDosages());
        assertEquals(timeline.getDosagePoints().size(), timeline.getTotalDosages());
    }
}
