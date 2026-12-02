package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate14Test {

    private MedicationCorrelationAnalysis build(long totalEvents, Map<MedicalEventCategory, Long> categories) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                totalEvents,
                50.0,
                0.5,
                categories,
                Map.of(),
                LocalDateTime.now()
        );
    }

    @Test
    void hasConcerningAdverseReactions_belowAndAboveThreshold() {
        // 1 of 10 = 10% -> not concerning (mutant returning true would fail here)
        assertFalse(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 1L))
                .hasConcerningAdverseReactions());

        // exactly 20% -> not greater than 0.2
        assertFalse(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 2L))
                .hasConcerningAdverseReactions());

        // no adverse reactions at all
        assertFalse(build(10L, Map.of(MedicalEventCategory.SYMPTOM, 10L))
                .hasConcerningAdverseReactions());

        // 3 of 10 = 30% -> concerning
        assertTrue(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 3L))
                .hasConcerningAdverseReactions());
    }
}
