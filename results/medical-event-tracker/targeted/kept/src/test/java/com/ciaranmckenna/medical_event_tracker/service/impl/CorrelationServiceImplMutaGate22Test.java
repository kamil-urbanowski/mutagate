package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate22Test {

    @Test
    void calculateCorrelationStrengthReturnsPointFourForTwentyToFortyPercent() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        assertEquals(0.4, service.calculateCorrelationStrength(20.0), 0.0001);
        assertEquals(0.4, service.calculateCorrelationStrength(30.0), 0.0001);
        assertEquals(0.4, service.calculateCorrelationStrength(39.9), 0.0001);
    }
}
