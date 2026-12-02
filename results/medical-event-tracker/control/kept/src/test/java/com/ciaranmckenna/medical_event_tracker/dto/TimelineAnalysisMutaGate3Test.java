package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineAnalysisMutaGate3Test {

    @Test
    void getHighSeverityEvents_returnsOnlySevereEventsInOriginalOrder() {
        LocalDateTime now = LocalDateTime.now();

        TimelineDataPoint mild = new TimelineDataPoint(
                now.minusHours(1), "EVENT", "Mild headache", null, null,
                MedicalEventSeverity.MILD, null);
        TimelineDataPoint severeLater = new TimelineDataPoint(
                now.minusHours(2), "EVENT", "Severe seizure", null, null,
                MedicalEventSeverity.SEVERE, null);
        TimelineDataPoint moderate = new TimelineDataPoint(
                now.minusHours(3), "EVENT", "Moderate nausea", null, null,
                MedicalEventSeverity.MODERATE, null);
        TimelineDataPoint severeEarlier = new TimelineDataPoint(
                now.minusHours(10), "EVENT", "Severe rash", null, null,
                MedicalEventSeverity.SEVERE, null);

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                List.of(mild, severeLater, moderate, severeEarlier),
                now);

        List<TimelineDataPoint> result = timeline.getHighSeverityEvents();

        assertEquals(2, result.size());
        assertEquals(List.of(severeLater, severeEarlier), result);
        assertTrue(result.stream().noneMatch(p -> p == mild || p == moderate));

        TimelineAnalysis noSevere = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                List.of(mild, moderate),
                now);
        assertTrue(noSevere.getHighSeverityEvents().isEmpty());
    }
}
