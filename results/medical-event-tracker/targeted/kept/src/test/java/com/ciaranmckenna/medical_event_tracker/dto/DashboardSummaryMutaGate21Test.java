package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate21Test {

    private DashboardSummary summary(Long totalEvents, Long recent) {
        return new DashboardSummary(
                UUID.randomUUID(),
                totalEvents,
                5L,
                Map.of(),
                Map.of(),
                recent,
                LocalDateTime.now()
        );
    }

    @Test
    void hasIncreasedRecentActivity_coversGuardAndRatioBranches() {
        // Valid data above threshold: must reach the ratio comparison and return true
        assertTrue(summary(10L, 5L).hasIncreasedRecentActivity());

        // Valid data below threshold: ratio comparison returns false
        assertFalse(summary(10L, 1L).hasIncreasedRecentActivity());

        // Guard branches
        assertFalse(summary(0L, 5L).hasIncreasedRecentActivity());
        assertFalse(summary(null, 5L).hasIncreasedRecentActivity());
        assertFalse(summary(10L, null).hasIncreasedRecentActivity());
    }
}
