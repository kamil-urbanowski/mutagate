package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineDataPointMutaGate3Test {

    @Test
    void getFormattedValue_withValueAndUnit_returnsValueSpaceUnit() {
        TimelineDataPoint dataPoint = new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 10, 0),
                "DOSAGE",
                "Paracetamol",
                new BigDecimal("500.0"),
                "mg",
                MedicalEventSeverity.MILD,
                null
        );

        assertEquals("500.0 mg", dataPoint.getFormattedValue());
    }
}
