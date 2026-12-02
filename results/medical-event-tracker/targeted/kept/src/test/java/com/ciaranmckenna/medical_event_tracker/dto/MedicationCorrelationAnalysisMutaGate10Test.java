package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate10Test {

    private MedicationCorrelationAnalysis build(Long totalEvents, Map<MedicalEventCategory, Long> categories) {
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
    void hasConcerningAdverseReactions_guardAndNormalPaths() {
        // Normal path: 3 of 10 adverse reactions (30%) is concerning
        assertTrue(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 3L))
                .hasConcerningAdverseReactions());

        // Normal path: 1 of 10 (10%) is not concerning
        assertFalse(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 1L))
                .hasConcerningAdverseReactions());

        // Guard: null category map
        assertFalse(build(5L, null).hasConcerningAdverseReactions());

        // Guard: null total
        assertFalse(build(null, Map.of(MedicalEventCategory.ADVERSE_REACTION, 3L))
                .hasConcerningAdverseReactions());

        // Guard: zero total
        assertFalse(build(0L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 3L))
                .hasConcerningAdverseReactions());
    }
}
