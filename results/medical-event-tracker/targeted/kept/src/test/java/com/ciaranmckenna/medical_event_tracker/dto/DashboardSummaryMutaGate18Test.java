package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate18Test {

    private DashboardSummary summary(long total, long recent) {
        return new DashboardSummary(
                UUID.randomUUID(),
                total,
                0L,
                Map.of(),
                Map.of(),
                recent,
                LocalDateTime.now()
        );
    }

    @Test
    void hasIncreasedRecentActivity_boundaryAtThirtyPercent() {
        // Exactly 30% (3/10 == 0.3 as a double) must not count as increased
        assertFalse(summary(10L, 3L).hasIncreasedRecentActivity());
        // Just above the boundary counts as increased
        assertTrue(summary(10L, 4L).hasIncreasedRecentActivity());
        // Below the boundary does not
        assertFalse(summary(10L, 2L).hasIncreasedRecentActivity());
    }
}
