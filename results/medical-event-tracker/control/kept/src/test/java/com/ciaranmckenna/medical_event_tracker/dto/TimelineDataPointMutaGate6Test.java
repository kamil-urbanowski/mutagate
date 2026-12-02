package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineDataPointMutaGate6Test {

    private TimelineDataPoint withSeverity(MedicalEventSeverity severity) {
        return new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 12, 0),
                "EVENT",
                "Test description",
                null,
                null,
                severity,
                null
        );
    }

    @Test
    void isHighSeverity_coversAllSeverityValuesAndNull() {
        assertFalse(withSeverity(MedicalEventSeverity.MILD).isHighSeverity());
        assertFalse(withSeverity(MedicalEventSeverity.MODERATE).isHighSeverity());
        assertTrue(withSeverity(MedicalEventSeverity.SEVERE).isHighSeverity());
        assertTrue(withSeverity(MedicalEventSeverity.CRITICAL).isHighSeverity());
        assertFalse(withSeverity(null).isHighSeverity());
    }
}
