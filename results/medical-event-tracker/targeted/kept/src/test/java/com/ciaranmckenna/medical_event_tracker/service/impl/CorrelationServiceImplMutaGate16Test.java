package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate16Test {

    @Test
    void calculateCorrelationStrength_coversBoundaryAtFortyAndNeighbours() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        // Exactly at the boundary: original returns 0.6, negated mutant would fall through to 0.4
        assertEquals(0.6, service.calculateCorrelationStrength(40.0), 0.0001);
        // Inside the 40-60 band: mutant would return 0.4
        assertEquals(0.6, service.calculateCorrelationStrength(50.0), 0.0001);
        // Just below the boundary: mutant would return 0.6
        assertEquals(0.4, service.calculateCorrelationStrength(39.9), 0.0001);
        // Just below the 60 boundary
        assertEquals(0.6, service.calculateCorrelationStrength(59.9), 0.0001);
    }
}
