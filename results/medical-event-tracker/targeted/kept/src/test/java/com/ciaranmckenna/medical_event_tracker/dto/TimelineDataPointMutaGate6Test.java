package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineDataPointMutaGate6Test {

    @Test
    void hasQuantitativeValue_reflectsWhetherValueIsPresent() {
        LocalDateTime timestamp = LocalDateTime.of(2024, 1, 1, 12, 0);

        TimelineDataPoint withValue = new TimelineDataPoint(
                timestamp,
                "DOSAGE",
                "Dose",
                new BigDecimal("500.0"),
                "mg",
                MedicalEventSeverity.MILD,
                null);

        TimelineDataPoint withoutValue = new TimelineDataPoint(
                timestamp,
                "EVENT",
                "Headache",
                null,
                null,
                MedicalEventSeverity.MILD,
                null);

        assertTrue(withValue.hasQuantitativeValue());
        assertFalse(withoutValue.hasQuantitativeValue());
    }
}
