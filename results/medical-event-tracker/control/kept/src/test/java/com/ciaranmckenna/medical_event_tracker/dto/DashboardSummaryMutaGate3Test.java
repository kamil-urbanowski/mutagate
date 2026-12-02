package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate3Test {

    private DashboardSummary build(Long totalEvents, Map<MedicalEventSeverity, Long> severity) {
        return new DashboardSummary(
                UUID.randomUUID(),
                totalEvents,
                0L,
                Map.<MedicalEventCategory, Long>of(),
                severity,
                0L,
                LocalDateTime.now()
        );
    }

    @Test
    void highSeverityPercentage_behaviour() {
        // severe + critical combined
        assertEquals(30.0, build(100L, Map.of(
                MedicalEventSeverity.MILD, 50L,
                MedicalEventSeverity.MODERATE, 20L,
                MedicalEventSeverity.SEVERE, 10L,
                MedicalEventSeverity.CRITICAL, 20L)).getHighSeverityEventPercentage(), 1e-9);

        // only severe
        assertEquals(25.0, build(40L, Map.of(
                MedicalEventSeverity.SEVERE, 10L)).getHighSeverityEventPercentage(), 1e-9);

        // only critical
        assertEquals(50.0, build(20L, Map.of(
                MedicalEventSeverity.CRITICAL, 10L)).getHighSeverityEventPercentage(), 1e-9);

        // no high severity entries
        assertEquals(0.0, build(10L, Map.of(
                MedicalEventSeverity.MILD, 5L)).getHighSeverityEventPercentage(), 1e-9);

        // empty map
        assertEquals(0.0, build(10L, Map.of()).getHighSeverityEventPercentage(), 1e-9);

        // zero total
        assertEquals(0.0, build(0L, Map.of(
                MedicalEventSeverity.SEVERE, 5L)).getHighSeverityEventPercentage(), 1e-9);

        // null total
        assertEquals(0.0, build(null, Map.of(
                MedicalEventSeverity.SEVERE, 5L)).getHighSeverityEventPercentage(), 1e-9);

        // null map
        assertEquals(0.0, build(10L, null).getHighSeverityEventPercentage(), 1e-9);

        // non-integer result
        assertEquals(100.0 / 3.0, build(3L, Map.of(
                MedicalEventSeverity.CRITICAL, 1L)).getHighSeverityEventPercentage(), 1e-9);

        // all high severity can reach 100
        assertEquals(100.0, build(7L, Map.of(
                MedicalEventSeverity.SEVERE, 3L,
                MedicalEventSeverity.CRITICAL, 4L)).getHighSeverityEventPercentage(), 1e-9);

        // high severity exceeding total is not capped
        assertEquals(200.0, build(5L, Map.of(
                MedicalEventSeverity.SEVERE, 5L,
                MedicalEventSeverity.CRITICAL, 5L)).getHighSeverityEventPercentage(), 1e-9);
    }
}
