package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate12Test {

    @Test
    void correlationStrengthAtBoundaryOfTwentyPercent() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        assertEquals(0.4, service.calculateCorrelationStrength(20.0), 0.0);
        assertEquals(0.2, service.calculateCorrelationStrength(19.99), 0.0);
    }
}
