package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate5Test {

    @Test
    void calculateCorrelationPercentage_coversZeroCapAndProportionalCases() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        // zero dosages returns 0 regardless of event count
        assertEquals(0.0, service.calculateCorrelationPercentage(0, 0), 0.0);
        assertEquals(0.0, service.calculateCorrelationPercentage(0, 5), 0.0);

        // zero events with dosages
        assertEquals(0.0, service.calculateCorrelationPercentage(10, 0), 0.0);

        // proportional values
        assertEquals(50.0, service.calculateCorrelationPercentage(4, 2), 1e-9);
        assertEquals(25.0, service.calculateCorrelationPercentage(4, 1), 1e-9);
        assertEquals(10.0, service.calculateCorrelationPercentage(10, 1), 1e-9);
        assertEquals(100.0 / 3.0, service.calculateCorrelationPercentage(3, 1), 1e-9);

        // exactly 100
        assertEquals(100.0, service.calculateCorrelationPercentage(5, 5), 0.0);

        // capped at 100 when events exceed dosages
        assertEquals(100.0, service.calculateCorrelationPercentage(5, 6), 0.0);
        assertEquals(100.0, service.calculateCorrelationPercentage(1, 1000), 0.0);

        // negative event count yields negative percentage (no lower clamp)
        assertEquals(-50.0, service.calculateCorrelationPercentage(2, -1), 1e-9);
    }
}
