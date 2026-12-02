package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate4Test {

    @Test
    void getAverageEventsPerDay_handlesNonNullAndNullTotals() {
        DashboardSummary withTotal = new DashboardSummary(
                UUID.randomUUID(), 60L, 10L, Map.of(), Map.of(), 5L, LocalDateTime.now());
        assertEquals(2.0, withTotal.getAverageEventsPerDay(), 1e-9);

        DashboardSummary withNullTotal = new DashboardSummary(
                UUID.randomUUID(), null, 10L, Map.of(), Map.of(), 5L, LocalDateTime.now());
        assertEquals(0.0, withNullTotal.getAverageEventsPerDay(), 1e-9);
    }
}
