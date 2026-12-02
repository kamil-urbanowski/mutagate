package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineDataPointMutaGate1Test {

    private TimelineDataPoint point(BigDecimal value, String unit) {
        return new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 12, 0),
                "DOSAGE",
                "desc",
                value,
                unit,
                MedicalEventSeverity.MILD,
                null);
    }

    @Test
    void getFormattedValue_coversNullValueAndUnitVariants() {
        // null value with a unit present -> empty string
        assertEquals("", point(null, "mg").getFormattedValue());
        // null value with null unit -> empty string
        assertEquals("", point(null, null).getFormattedValue());

        // value with unit -> "value unit"
        assertEquals("500.0 mg", point(new BigDecimal("500.0"), "mg").getFormattedValue());

        // null unit -> value only
        assertEquals("12.50", point(new BigDecimal("12.50"), null).getFormattedValue());

        // empty unit -> value only
        assertEquals("7", point(new BigDecimal("7"), "").getFormattedValue());

        // whitespace-only unit -> value only (no trailing space)
        assertEquals("3.5", point(new BigDecimal("3.5"), "   ").getFormattedValue());

        // unit is not trimmed in output when it has content
        assertEquals("2 ml ", point(new BigDecimal("2"), "ml ").getFormattedValue());

        // zero value is still formatted (not treated as absent)
        assertEquals("0 mg", point(BigDecimal.ZERO, "mg").getFormattedValue());

        // negative value keeps its sign
        assertEquals("-1.5 mg", point(new BigDecimal("-1.5"), "mg").getFormattedValue());
    }
}
