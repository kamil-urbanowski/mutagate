package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate3Test {

    private static MedicationCorrelationAnalysis build(Long totalEvents,
                                                       Map<MedicalEventCategory, Long> categories) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
                10L,
                totalEvents,
                50.0,
                0.5,
                categories,
                Map.<MedicalEventSeverity, Long>of(),
                LocalDateTime.now()
        );
    }

    @Test
    void hasConcerningAdverseReactions_boundaryAndEdgeCases() {
        // Exactly 20% is not above the threshold
        assertFalse(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 2L))
                .hasConcerningAdverseReactions());

        // Just above 20%
        assertTrue(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 3L))
                .hasConcerningAdverseReactions());

        // Just below 20%
        assertFalse(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 1L))
                .hasConcerningAdverseReactions());

        // All events adverse
        assertTrue(build(4L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 4L))
                .hasConcerningAdverseReactions());

        // Other categories dominate, no adverse reactions present
        assertFalse(build(10L, Map.of(MedicalEventCategory.SYMPTOM, 10L))
                .hasConcerningAdverseReactions());

        // Non-adverse categories are ignored even when large
        assertFalse(build(10L, Map.of(
                MedicalEventCategory.SYMPTOM, 8L,
                MedicalEventCategory.ADVERSE_REACTION, 2L))
                .hasConcerningAdverseReactions());

        // Zero total events
        assertFalse(build(0L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L))
                .hasConcerningAdverseReactions());

        // Null total events
        assertFalse(build(null, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L))
                .hasConcerningAdverseReactions());

        // Null category map
        assertFalse(build(10L, null).hasConcerningAdverseReactions());

        // Empty category map
        assertFalse(build(10L, Map.of()).hasConcerningAdverseReactions());
    }
}
