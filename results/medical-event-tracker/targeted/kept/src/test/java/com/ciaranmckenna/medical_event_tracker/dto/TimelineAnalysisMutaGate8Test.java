package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineAnalysisMutaGate8Test {

    @Test
    void hasData_reflectsNullEmptyAndNonEmptyDataPoints() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        TimelineDataPoint point = new TimelineDataPoint(
                now, "DOSAGE", "500mg medication", null, "mg", null, null);

        TimelineAnalysis withData = new TimelineAnalysis(
                patientId, now.minusDays(1), now, List.of(point), now);
        TimelineAnalysis empty = new TimelineAnalysis(
                patientId, now.minusDays(1), now, List.of(), now);
        TimelineAnalysis nullList = new TimelineAnalysis(
                patientId, now.minusDays(1), now, null, now);

        assertTrue(withData.hasData());
        assertFalse(empty.hasData());
        assertFalse(nullList.hasData());
    }
}
