package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineAnalysisMutaGate6Test {

    @Test
    void getTotalDosages_countsOnlyDosagePoints() {
        LocalDateTime now = LocalDateTime.now();
        List<TimelineDataPoint> points = List.of(
                new TimelineDataPoint(now.minusHours(3), "DOSAGE", "dose 1",
                        new BigDecimal("500"), "mg", null, null),
                new TimelineDataPoint(now.minusHours(2), "DOSAGE", "dose 2",
                        new BigDecimal("500"), "mg", null, null),
                new TimelineDataPoint(now.minusHours(1), "EVENT", "headache",
                        null, null, MedicalEventSeverity.MILD, null)
        );

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                points,
                now
        );

        assertEquals(2L, timeline.getTotalDosages());
    }
}
