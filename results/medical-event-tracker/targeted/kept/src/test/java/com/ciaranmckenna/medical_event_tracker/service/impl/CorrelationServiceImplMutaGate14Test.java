package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate14Test {

    @Test
    void correlationStrengthAtAndAboveEightyIsOne() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        assertEquals(1.0, service.calculateCorrelationStrength(80.0), 0.0);
        assertEquals(1.0, service.calculateCorrelationStrength(100.0), 0.0);
        assertEquals(0.8, service.calculateCorrelationStrength(79.9), 0.0);
    }
}
