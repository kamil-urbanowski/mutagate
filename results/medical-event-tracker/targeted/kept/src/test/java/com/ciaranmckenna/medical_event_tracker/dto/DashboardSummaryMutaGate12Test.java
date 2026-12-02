package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardSummaryMutaGate12Test {

    @Test
    void getMostCommonEventCategory_handlesNonEmptyNullAndEmptyMaps() {
        DashboardSummary nonEmpty = new DashboardSummary(
                UUID.randomUUID(),
                10L,
                5L,
                Map.of(MedicalEventCategory.SYMPTOM, 2L, MedicalEventCategory.EMERGENCY, 7L),
                Map.of(),
                1L,
                LocalDateTime.now());
        assertEquals(MedicalEventCategory.EMERGENCY, nonEmpty.getMostCommonEventCategory());

        DashboardSummary nullMap = new DashboardSummary(
                UUID.randomUUID(), 0L, 0L, null, Map.of(), 0L, LocalDateTime.now());
        assertNull(nullMap.getMostCommonEventCategory());

        DashboardSummary emptyMap = new DashboardSummary(
                UUID.randomUUID(), 0L, 0L, Map.of(), Map.of(), 0L, LocalDateTime.now());
        assertNull(emptyMap.getMostCommonEventCategory());
    }
}
