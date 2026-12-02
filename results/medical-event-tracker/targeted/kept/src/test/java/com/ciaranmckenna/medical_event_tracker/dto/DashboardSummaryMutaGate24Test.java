package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

class DashboardSummaryMutaGate24Test {

    @Test
    void hasIncreasedRecentActivity_returnsFalseWhenTotalEventsIsZero() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                0L,
                0L,
                Map.of(),
                Map.of(),
                5L,
                LocalDateTime.now()
        );

        assertFalse(summary.hasIncreasedRecentActivity());
    }
}
