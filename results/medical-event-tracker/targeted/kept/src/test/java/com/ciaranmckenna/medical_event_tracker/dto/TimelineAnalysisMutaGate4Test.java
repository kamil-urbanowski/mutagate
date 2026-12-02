package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TimelineAnalysisMutaGate4Test {

    @Test
    void getEventPoints_returnsOnlyMedicalEventPoints() {
        LocalDateTime now = LocalDateTime.now();

        TimelineDataPoint event = new TimelineDataPoint(
                now.minusHours(1),
                "EVENT",
                "Mild headache",
                null,
                null,
                MedicalEventSeverity.MILD,
                new BigDecimal("23.0")
        );
        TimelineDataPoint dosage = new TimelineDataPoint(
                now.minusHours(2),
                "DOSAGE",
                "Morning dose",
                new BigDecimal("500.0"),
                "mg",
                null,
                null
        );

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                List.of(event, dosage),
                now
        );

        List<TimelineDataPoint> result = timeline.getEventPoints();

        assertEquals(1, result.size());
        assertSame(event, result.get(0));
        assertEquals(1L, timeline.getTotalEvents());
    }
}
