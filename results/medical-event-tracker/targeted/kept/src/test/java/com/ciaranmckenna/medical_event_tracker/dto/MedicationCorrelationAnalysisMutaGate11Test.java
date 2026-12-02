package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate11Test {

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
    void hasConcerningAdverseReactions_guardConditions() {
        // null category map -> false
        assertFalse(build(10L, null).hasConcerningAdverseReactions());

        // null total -> false
        assertFalse(build(null, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L))
                .hasConcerningAdverseReactions());

        // zero total -> false (not division by zero => infinity => true)
        assertFalse(build(0L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L))
                .hasConcerningAdverseReactions());

        // normal concerning case -> true
        assertTrue(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L))
                .hasConcerningAdverseReactions());

        // normal non-concerning case -> false
        assertFalse(build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 1L))
                .hasConcerningAdverseReactions());
    }
}
