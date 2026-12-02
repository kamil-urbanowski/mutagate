package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardSummaryMutaGate2Test {

    private DashboardSummary summaryWith(Map<MedicalEventSeverity, Long> bySeverity) {
        return new DashboardSummary(
                UUID.randomUUID(),
                10L,
                5L,
                Map.of(),
                bySeverity,
                2L,
                LocalDateTime.now()
        );
    }

    @Test
    void getMostCommonEventSeverity_coversNullEmptySingleAndMaxSelection() {
        // null map
        assertNull(summaryWith(null).getMostCommonEventSeverity());

        // empty map
        assertNull(summaryWith(Map.of()).getMostCommonEventSeverity());

        // single entry
        assertEquals(MedicalEventSeverity.CRITICAL,
                summaryWith(Map.of(MedicalEventSeverity.CRITICAL, 1L)).getMostCommonEventSeverity());

        // max is the last enum constant (not first)
        Map<MedicalEventSeverity, Long> lastMax = new EnumMap<>(MedicalEventSeverity.class);
        lastMax.put(MedicalEventSeverity.MILD, 1L);
        lastMax.put(MedicalEventSeverity.MODERATE, 2L);
        lastMax.put(MedicalEventSeverity.SEVERE, 3L);
        lastMax.put(MedicalEventSeverity.CRITICAL, 9L);
        assertEquals(MedicalEventSeverity.CRITICAL, summaryWith(lastMax).getMostCommonEventSeverity());

        // max is the first enum constant
        Map<MedicalEventSeverity, Long> firstMax = new EnumMap<>(MedicalEventSeverity.class);
        firstMax.put(MedicalEventSeverity.MILD, 50L);
        firstMax.put(MedicalEventSeverity.MODERATE, 2L);
        firstMax.put(MedicalEventSeverity.SEVERE, 3L);
        assertEquals(MedicalEventSeverity.MILD, summaryWith(firstMax).getMostCommonEventSeverity());

        // max in the middle, with a zero count present
        Map<MedicalEventSeverity, Long> middleMax = new EnumMap<>(MedicalEventSeverity.class);
        middleMax.put(MedicalEventSeverity.MILD, 0L);
        middleMax.put(MedicalEventSeverity.MODERATE, 7L);
        middleMax.put(MedicalEventSeverity.SEVERE, 4L);
        middleMax.put(MedicalEventSeverity.CRITICAL, 1L);
        assertEquals(MedicalEventSeverity.MODERATE, summaryWith(middleMax).getMostCommonEventSeverity());
    }
}
