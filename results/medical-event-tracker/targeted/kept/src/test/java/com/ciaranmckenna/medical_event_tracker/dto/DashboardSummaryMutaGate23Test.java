package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate23Test {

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
    void hasIncreasedRecentActivity_respectsThreshold() {
        // 50% > 30% -> true
        assertTrue(summary(10L, 5L).hasIncreasedRecentActivity());
        // 10% < 30% -> false
        assertFalse(summary(10L, 1L).hasIncreasedRecentActivity());
        // 0% -> false
        assertFalse(summary(10L, 0L).hasIncreasedRecentActivity());
    }
}
