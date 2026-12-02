package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class TimelineAnalysisMutaGate5Test {

    @Test
    void getHighSeverityEvents_returnsOnlyHighSeverityPoints() {
        LocalDateTime now = LocalDateTime.now();

        TimelineDataPoint mild = new TimelineDataPoint(
                now.minusHours(2), "EVENT", "Mild headache", null, null,
                MedicalEventSeverity.MILD, new BigDecimal("23.0"));
        TimelineDataPoint severe = new TimelineDataPoint(
                now.minusHours(1), "EVENT", "Severe seizure", null, null,
                MedicalEventSeverity.SEVERE, new BigDecimal("23.0"));
        TimelineDataPoint dosage = new TimelineDataPoint(
                now.minusHours(3), "DOSAGE", "500mg medication", new BigDecimal("500"), "mg",
                null, null);

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                List.of(mild, severe, dosage),
                now);

        List<TimelineDataPoint> result = timeline.getHighSeverityEvents();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertSame(severe, result.get(0));
    }
}
