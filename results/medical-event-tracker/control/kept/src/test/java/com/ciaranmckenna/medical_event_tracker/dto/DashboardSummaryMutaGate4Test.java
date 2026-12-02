package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate4Test {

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
    void hasIncreasedRecentActivity_coversThresholdAndNullAndZeroCases() {
        // null total events
        assertFalse(summary(null, 5L).hasIncreasedRecentActivity());
        // zero total events
        assertFalse(summary(0L, 5L).hasIncreasedRecentActivity());
        // null recent events
        assertFalse(summary(10L, null).hasIncreasedRecentActivity());

        // exactly 30% (3/10 = 0.3 is not strictly greater than 0.3 in double arithmetic)
        assertFalse(summary(10L, 3L).hasIncreasedRecentActivity());
        // below threshold
        assertFalse(summary(10L, 2L).hasIncreasedRecentActivity());
        assertFalse(summary(10L, 0L).hasIncreasedRecentActivity());

        // just above threshold
        assertTrue(summary(10L, 4L).hasIncreasedRecentActivity());
        assertTrue(summary(100L, 31L).hasIncreasedRecentActivity());
        // all events recent
        assertTrue(summary(10L, 10L).hasIncreasedRecentActivity());
        // recent greater than total still computed by ratio
        assertTrue(summary(10L, 20L).hasIncreasedRecentActivity());
    }
}
