package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate9Test {

    private MedicationCorrelationAnalysis build(Long totalEvents, Map<MedicalEventCategory, Long> categories) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                totalEvents,
                50.0,
                0.5,
                categories,
                Map.of(MedicalEventSeverity.MILD, 1L),
                LocalDateTime.now()
        );
    }

    @Test
    void hasConcerningAdverseReactions_guardConditions() {
        // Normal case: non-null map, non-null total, non-zero total, ratio 0.5 > 0.2
        assertTrue(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L)).hasConcerningAdverseReactions());

        // Ratio below threshold with valid data
        assertFalse(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 1L)).hasConcerningAdverseReactions());

        // Null category map
        assertFalse(build(10L, null).hasConcerningAdverseReactions());

        // Null total
        assertFalse(build(null, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L)).hasConcerningAdverseReactions());

        // Zero total
        assertFalse(build(0L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L)).hasConcerningAdverseReactions());
    }
}
