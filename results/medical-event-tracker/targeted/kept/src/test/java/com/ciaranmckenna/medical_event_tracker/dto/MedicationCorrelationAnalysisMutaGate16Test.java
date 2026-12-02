package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate16Test {

    private MedicationCorrelationAnalysis create(Double strength) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                5L,
                50.0,
                strength,
                Map.of(),
                Map.of(),
                LocalDateTime.now()
        );
    }

    @Test
    void hasStrongCorrelation_coversNullAboveBelowAndBoundary() {
        assertTrue(create(0.9).hasStrongCorrelation());
        assertTrue(create(0.7).hasStrongCorrelation());
        assertFalse(create(0.69).hasStrongCorrelation());
        assertFalse(create(0.0).hasStrongCorrelation());
        assertFalse(create(null).hasStrongCorrelation());
    }
}
