package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate5Test {

    private MedicationImpactAnalysis build(Long eventsWithin24Hours, Long symptomEvents) {
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
                LocalDateTime.now().minusDays(10),
                LocalDateTime.now(),
                10L,
                eventsWithin24Hours,
                0.0,
                symptomEvents,
                1L,
                0.0,
                0.5,
                Map.of("w", List.of(1L)),
                LocalDateTime.now()
        );
    }

    @Test
    void getSymptomEventRate_coversEdgeCases() {
        // normal ratio
        assertEquals(25.0, build(20L, 5L).getSymptomEventRate(), 1e-9);
        // fractional ratio (non-integer division must not truncate)
        assertEquals(100.0 / 3.0, build(3L, 1L).getSymptomEventRate(), 1e-9);
        // all events are symptoms
        assertEquals(100.0, build(7L, 7L).getSymptomEventRate(), 1e-9);
        // more symptoms than events is not capped
        assertEquals(200.0, build(5L, 10L).getSymptomEventRate(), 1e-9);
        // zero symptoms
        assertEquals(0.0, build(5L, 0L).getSymptomEventRate(), 1e-9);
        // zero denominator
        assertEquals(0.0, build(0L, 5L).getSymptomEventRate(), 1e-9);
        // null denominator
        assertEquals(0.0, build(null, 5L).getSymptomEventRate(), 1e-9);
        // null numerator
        assertEquals(0.0, build(5L, null).getSymptomEventRate(), 1e-9);
        // both null
        assertEquals(0.0, build(null, null).getSymptomEventRate(), 1e-9);
    }
}
