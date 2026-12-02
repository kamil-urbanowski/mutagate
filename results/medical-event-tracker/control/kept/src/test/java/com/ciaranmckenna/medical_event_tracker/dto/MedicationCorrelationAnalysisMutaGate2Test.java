package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationCorrelationAnalysisMutaGate2Test {

    private MedicationCorrelationAnalysis build(Map<MedicalEventSeverity, Long> severities) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
                10L,
                5L,
                50.0,
                0.5,
                Map.of(),
                severities,
                LocalDateTime.now()
        );
    }

    @Test
    void getMostCommonEventSeverity_behaviors() {
        // null map
        assertNull(build(null).getMostCommonEventSeverity());

        // empty map
        assertNull(build(Map.of()).getMostCommonEventSeverity());

        // single entry
        assertEquals(MedicalEventSeverity.CRITICAL,
                build(Map.of(MedicalEventSeverity.CRITICAL, 1L)).getMostCommonEventSeverity());

        // max is the last declared enum
        Map<MedicalEventSeverity, Long> lastMax = new EnumMap<>(MedicalEventSeverity.class);
        lastMax.put(MedicalEventSeverity.MILD, 1L);
        lastMax.put(MedicalEventSeverity.MODERATE, 2L);
        lastMax.put(MedicalEventSeverity.SEVERE, 3L);
        lastMax.put(MedicalEventSeverity.CRITICAL, 9L);
        assertEquals(MedicalEventSeverity.CRITICAL,
                build(lastMax).getMostCommonEventSeverity());

        // max is the first declared enum, not determined by key ordering
        Map<MedicalEventSeverity, Long> firstMax = new EnumMap<>(MedicalEventSeverity.class);
        firstMax.put(MedicalEventSeverity.MILD, 50L);
        firstMax.put(MedicalEventSeverity.MODERATE, 2L);
        firstMax.put(MedicalEventSeverity.SEVERE, 3L);
        firstMax.put(MedicalEventSeverity.CRITICAL, 1L);
        assertEquals(MedicalEventSeverity.MILD,
                build(firstMax).getMostCommonEventSeverity());

        // max in the middle
        Map<MedicalEventSeverity, Long> middleMax = new EnumMap<>(MedicalEventSeverity.class);
        middleMax.put(MedicalEventSeverity.MILD, 4L);
        middleMax.put(MedicalEventSeverity.MODERATE, 7L);
        middleMax.put(MedicalEventSeverity.SEVERE, 6L);
        assertEquals(MedicalEventSeverity.MODERATE,
                build(middleMax).getMostCommonEventSeverity());

        // zero counts mixed with a positive count
        Map<MedicalEventSeverity, Long> zeros = new EnumMap<>(MedicalEventSeverity.class);
        zeros.put(MedicalEventSeverity.MILD, 0L);
        zeros.put(MedicalEventSeverity.SEVERE, 1L);
        zeros.put(MedicalEventSeverity.CRITICAL, 0L);
        assertEquals(MedicalEventSeverity.SEVERE,
                build(zeros).getMostCommonEventSeverity());
    }
}
