package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate3Test {

    @Test
    void getAverageEventsPerDay_dividesTotalEventsByThirty() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                60L,
                0L,
                Map.of(),
                Map.of(),
                0L,
                LocalDateTime.now()
        );

        assertEquals(2.0, summary.getAverageEventsPerDay(), 1e-9);

        DashboardSummary other = new DashboardSummary(
                UUID.randomUUID(),
                15L,
                0L,
                Map.of(),
                Map.of(),
                0L,
                LocalDateTime.now()
        );

        assertEquals(0.5, other.getAverageEventsPerDay(), 1e-9);
    }
}
