package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineDataPointMutaGate4Test {

    @Test
    void getFormattedValue_withValueAndNullUnit_returnsValueString() {
        TimelineDataPoint dataPoint = new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 10, 0),
                "EVENT",
                "Some event",
                new BigDecimal("42.5"),
                null,
                MedicalEventSeverity.MILD,
                null
        );

        assertEquals("42.5", dataPoint.getFormattedValue());
    }
}
