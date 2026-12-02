package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineDataPointMutaGate2Test {

    private TimelineDataPoint point(BigDecimal value, String unit) {
        return new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 12, 0),
                "DOSAGE",
                "Test dose",
                value,
                unit,
                MedicalEventSeverity.MILD,
                null
        );
    }

    @Test
    void getFormattedValue_handlesUnitPresentNullBlankAndEmpty() {
        BigDecimal value = new BigDecimal("500.0");

        // Non-blank unit is appended
        assertEquals("500.0 mg", point(value, "mg").getFormattedValue());

        // Null unit: just the value, no exception
        assertEquals("500.0", point(value, null).getFormattedValue());

        // Blank unit: just the value
        assertEquals("500.0", point(value, "   ").getFormattedValue());

        // Empty unit: just the value
        assertEquals("500.0", point(value, "").getFormattedValue());

        // Null value: empty string
        assertEquals("", point(null, "mg").getFormattedValue());
    }
}
