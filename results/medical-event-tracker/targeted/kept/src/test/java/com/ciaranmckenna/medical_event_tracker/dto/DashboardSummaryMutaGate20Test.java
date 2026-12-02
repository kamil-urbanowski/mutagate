package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate20Test {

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
    void hasIncreasedRecentActivity_coversGuardAndComputation() {
        // Normal path: 5/10 = 0.5 > 0.3
        assertTrue(summary(10L, 5L).hasIncreasedRecentActivity());
        // Normal path: 2/10 = 0.2 <= 0.3
        assertFalse(summary(10L, 2L).hasIncreasedRecentActivity());
        // Guard: total events zero
        assertFalse(summary(0L, 5L).hasIncreasedRecentActivity());
        // Guard: total events null
        assertFalse(summary(null, 5L).hasIncreasedRecentActivity());
        // Guard: recent events null
        assertFalse(summary(10L, null).hasIncreasedRecentActivity());
    }
}
