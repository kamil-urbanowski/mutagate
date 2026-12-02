package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate33Test {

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
                50.0,
                symptomEvents,
                1L,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void getSymptomEventRate_computesPercentageAndHandlesGuards() {
        // Normal case: 5 / 20 * 100 = 25.0
        assertEquals(25.0, build(20L, 5L).getSymptomEventRate(), 0.0001);

        // Zero denominator returns 0.0
        assertEquals(0.0, build(0L, 5L).getSymptomEventRate(), 0.0001);

        // Null symptom events returns 0.0
        assertEquals(0.0, build(20L, null).getSymptomEventRate(), 0.0001);

        // Null events within 24 hours returns 0.0
        assertEquals(0.0, build(null, 5L).getSymptomEventRate(), 0.0001);
    }
}
