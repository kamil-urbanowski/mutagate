package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineDataPointMutaGate5Test {

    @Test
    void hasQuantitativeValue_reflectsWhetherValueIsNull() {
        LocalDateTime now = LocalDateTime.of(2026, 1, 1, 10, 0);

        TimelineDataPoint withNullValue = new TimelineDataPoint(
                now, "EVENT", "Headache", null, null, MedicalEventSeverity.MILD, null);
        TimelineDataPoint withZeroValue = new TimelineDataPoint(
                now, "EVENT", "Headache", BigDecimal.ZERO, null, MedicalEventSeverity.MILD, null);
        TimelineDataPoint withPositiveValue = new TimelineDataPoint(
                now, "DOSAGE", "Dose", new BigDecimal("500.0"), "mg", null, null);
        TimelineDataPoint withNegativeValue = new TimelineDataPoint(
                now, "DOSAGE", "Dose", new BigDecimal("-1"), null, null, null);
        TimelineDataPoint withValueAndNoUnit = new TimelineDataPoint(
                now, "DOSAGE", "Dose", new BigDecimal("2.5"), null, null, null);

        assertFalse(withNullValue.hasQuantitativeValue());
        assertTrue(withZeroValue.hasQuantitativeValue());
        assertTrue(withPositiveValue.hasQuantitativeValue());
        assertTrue(withNegativeValue.hasQuantitativeValue());
        assertTrue(withValueAndNoUnit.hasQuantitativeValue());
    }
}
