package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate17Test {

    private static MedicationCorrelationAnalysis withStrength(Double strength) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                5L,
                50.0,
                strength,
                Map.<MedicalEventCategory, Long>of(),
                Map.<MedicalEventSeverity, Long>of(),
                LocalDateTime.now()
        );
    }

    @Test
    void hasStrongCorrelation_respectsNullAndThreshold() {
        assertTrue(withStrength(0.8).hasStrongCorrelation());
        assertTrue(withStrength(0.7).hasStrongCorrelation());
        assertTrue(withStrength(1.0).hasStrongCorrelation());
        assertFalse(withStrength(0.69).hasStrongCorrelation());
        assertFalse(withStrength(0.0).hasStrongCorrelation());
        assertFalse(withStrength(null).hasStrongCorrelation());
    }
}
