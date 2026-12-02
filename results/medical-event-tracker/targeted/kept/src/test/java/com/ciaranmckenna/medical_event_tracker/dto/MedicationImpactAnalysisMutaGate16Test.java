package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate16Test {

    private MedicationImpactAnalysis build(Double score) {
        LocalDateTime now = LocalDateTime.now();
        Map<String, List<Long>> trends = Map.of("week1", List.of(1L));
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                5L,
                50.0,
                2L,
                1L,
                50.0,
                score,
                trends,
                now
        );
    }

    @Test
    void effectivenessCategory_boundaryAtPointFour_isModerate() {
        assertEquals("MODERATE", build(0.4).getEffectivenessCategory());
    }
}
