package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate17Test {

    @Test
    void calculateCorrelationStrength_returnsExpectedScoreForEachBand() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        assertEquals(1.0, service.calculateCorrelationStrength(90.0), 0.0001);
        assertEquals(0.8, service.calculateCorrelationStrength(70.0), 0.0001);
        assertEquals(0.6, service.calculateCorrelationStrength(50.0), 0.0001);
        assertEquals(0.4, service.calculateCorrelationStrength(30.0), 0.0001);
        assertEquals(0.4, service.calculateCorrelationStrength(20.0), 0.0001);
        assertEquals(0.2, service.calculateCorrelationStrength(10.0), 0.0001);
        assertEquals(0.0, service.calculateCorrelationStrength(0.0), 0.0001);
    }
}
