package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate25Test {

    @Test
    void hasIncreasedRecentActivity_reflectsRecentEventRatio() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        DashboardSummary low = new DashboardSummary(
                patientId, 100L, 10L, Map.of(), Map.of(), 10L, now);
        DashboardSummary high = new DashboardSummary(
                patientId, 100L, 10L, Map.of(), Map.of(), 50L, now);

        assertFalse(low.hasIncreasedRecentActivity());
        assertTrue(high.hasIncreasedRecentActivity());
    }
}
