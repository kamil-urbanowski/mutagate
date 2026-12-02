package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate7Test {

    @Test
    void calculateCorrelationPercentageHandlesZeroAndNonZeroDosageCounts() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        assertEquals(0.0, service.calculateCorrelationPercentage(0, 5), 0.0001);
        assertEquals(50.0, service.calculateCorrelationPercentage(4, 2), 0.0001);
        assertEquals(100.0, service.calculateCorrelationPercentage(2, 10), 0.0001);
    }
}
