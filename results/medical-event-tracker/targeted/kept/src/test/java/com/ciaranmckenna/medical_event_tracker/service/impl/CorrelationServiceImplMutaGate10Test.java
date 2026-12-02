package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate10Test {

    @Test
    void correlationStrengthAtSixtyBoundaryReturnsPointEight() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        assertEquals(0.8, service.calculateCorrelationStrength(60.0), 0.0);
        assertEquals(0.6, service.calculateCorrelationStrength(59.99), 0.0);
        assertEquals(0.8, service.calculateCorrelationStrength(79.99), 0.0);
        assertEquals(1.0, service.calculateCorrelationStrength(80.0), 0.0);
    }
}
