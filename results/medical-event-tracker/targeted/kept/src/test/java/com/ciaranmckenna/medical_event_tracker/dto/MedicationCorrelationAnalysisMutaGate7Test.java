package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate7Test {

    private MedicationCorrelationAnalysis build(long totalEvents, long adverse) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                totalEvents,
                50.0,
                0.5,
                Map.of(MedicalEventCategory.ADVERSE_REACTION, adverse),
                Map.of(MedicalEventSeverity.MILD, totalEvents),
                LocalDateTime.now()
        );
    }

    @Test
    void hasConcerningAdverseReactions_exactlyTwentyPercent_isNotConcerning() {
        // Exactly 20% (1 of 5) must not be concerning: the threshold is strictly greater than 0.2
        assertFalse(build(5L, 1L).hasConcerningAdverseReactions());
        // Just above 20% (2 of 6 is about 33%) is concerning
        assertTrue(build(6L, 2L).hasConcerningAdverseReactions());
    }
}
