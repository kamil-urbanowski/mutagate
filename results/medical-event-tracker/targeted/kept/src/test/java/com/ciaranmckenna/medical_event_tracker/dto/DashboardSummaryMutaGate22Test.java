package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate22Test {

    private DashboardSummary summary(Long totalEvents, Long recent) {
        return new DashboardSummary(
                UUID.randomUUID(),
                totalEvents,
                0L,
                Map.of(),
                Map.of(),
                recent,
                LocalDateTime.now()
        );
    }

    @Test
    void hasIncreasedRecentActivity_coversGuardAndRatioBranches() {
        // Normal case above threshold: must be true
        assertTrue(summary(10L, 5L).hasIncreasedRecentActivity());

        // Normal case below threshold: must be false
        assertFalse(summary(10L, 1L).hasIncreasedRecentActivity());

        // Guard conditions: all return false
        assertFalse(summary(null, 5L).hasIncreasedRecentActivity());
        assertFalse(summary(0L, 5L).hasIncreasedRecentActivity());
        assertFalse(summary(10L, null).hasIncreasedRecentActivity());
    }
}
