package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

class MedicationImpactAnalysisMutaGate41Test {

    @Test
    void hasConcerningSideEffects_returnsFalseWhenEventsWithin24HoursIsZero() {
        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now(),
                10L,
                0L,
                0.0,
                0L,
                5L,
                50.0,
                0.5,
                Map.of("week1", List.of(1L)),
                LocalDateTime.now()
        );

        assertFalse(analysis.hasConcerningSideEffects());
    }
}
