package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate2Test {

    @Test
    void getAverageDosagesPerDay_handlesNonNullAndNullTotals() {
        DashboardSummary nonNull = new DashboardSummary(
                UUID.randomUUID(), 10L, 60L, Map.of(), Map.of(), 1L, LocalDateTime.now());
        assertEquals(2.0, nonNull.getAverageDosagesPerDay(), 1e-9);

        DashboardSummary nullTotal = new DashboardSummary(
                UUID.randomUUID(), 10L, null, Map.of(), Map.of(), 1L, LocalDateTime.now());
        assertEquals(0.0, nullTotal.getAverageDosagesPerDay(), 1e-9);
    }
}
