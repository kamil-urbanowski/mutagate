package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineDataPointMutaGate5Test {

    @Test
    void hasQuantitativeValue_reflectsWhetherValueIsPresent() {
        LocalDateTime now = LocalDateTime.now();

        TimelineDataPoint withValue = new TimelineDataPoint(
                now, "DOSAGE", "Dose", new BigDecimal("500.0"), "mg",
                MedicalEventSeverity.MILD, null);
        TimelineDataPoint withoutValue = new TimelineDataPoint(
                now, "EVENT", "Headache", null, null,
                MedicalEventSeverity.MILD, null);

        assertTrue(withValue.hasQuantitativeValue());
        assertFalse(withoutValue.hasQuantitativeValue());
    }
}
