package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate31Test {

    private MedicationImpactAnalysis build(Long eventsWithin24Hours, Long symptomEvents) {
        LocalDateTime now = LocalDateTime.now();
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                eventsWithin24Hours,
                10.0,
                symptomEvents,
                1L,
                50.0,
                0.5,
                Map.of("week1", List.of(1L)),
                now
        );
    }

    @Test
    void getSymptomEventRate_handlesNormalZeroAndNullInputs() {
        // Normal case: 5 / 20 * 100 = 25.0
        assertEquals(25.0, build(20L, 5L).getSymptomEventRate(), 0.0001);

        // Zero events within 24 hours must return 0.0 (not infinity)
        assertEquals(0.0, build(0L, 5L).getSymptomEventRate(), 0.0);

        // Null symptom events must return 0.0
        assertEquals(0.0, build(10L, null).getSymptomEventRate(), 0.0);

        // Null events within 24 hours must return 0.0
        assertEquals(0.0, build(null, 5L).getSymptomEventRate(), 0.0);
    }
}
