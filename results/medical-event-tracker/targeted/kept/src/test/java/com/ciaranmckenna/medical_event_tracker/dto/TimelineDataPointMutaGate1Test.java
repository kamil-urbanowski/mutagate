package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineDataPointMutaGate1Test {

    private TimelineDataPoint point(BigDecimal value, String unit) {
        return new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 10, 0),
                "DOSAGE",
                "Test description",
                value,
                unit,
                MedicalEventSeverity.MILD,
                null
        );
    }

    @Test
    void getFormattedValue_handlesUnitPresentNullAndBlank() {
        BigDecimal value = new BigDecimal("500.0");

        // Non-blank unit: value and unit are joined
        assertEquals("500.0 mg", point(value, "mg").getFormattedValue());

        // Null unit: value only
        assertEquals("500.0", point(value, null).getFormattedValue());

        // Empty unit: value only
        assertEquals("500.0", point(value, "").getFormattedValue());

        // Whitespace-only unit: value only
        assertEquals("500.0", point(value, "   ").getFormattedValue());

        // Null value: empty string
        assertEquals("", point(null, "mg").getFormattedValue());
    }
}
