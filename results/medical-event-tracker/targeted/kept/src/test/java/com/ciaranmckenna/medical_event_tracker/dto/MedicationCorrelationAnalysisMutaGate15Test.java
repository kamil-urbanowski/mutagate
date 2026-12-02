package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate15Test {

    private MedicationCorrelationAnalysis withStrength(Double strength) {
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
    void hasStrongCorrelation_boundaryAtSevenTenths() {
        // exactly at the boundary must count as strong (>=); the mutant (>) would return false
        assertTrue(withStrength(0.7).hasStrongCorrelation());
        assertTrue(withStrength(0.8).hasStrongCorrelation());
        assertFalse(withStrength(0.69).hasStrongCorrelation());
        assertFalse(withStrength(null).hasStrongCorrelation());
    }
}
