package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TimelineAnalysisMutaGate4Test {

    @Test
    void getChronologicalDataPoints_sortsAscendingAndDoesNotMutateOriginal() {
        LocalDateTime base = LocalDateTime.of(2024, 1, 10, 12, 0);

        TimelineDataPoint late = new TimelineDataPoint(base.plusHours(5), "EVENT", "late", null, null,
                MedicalEventSeverity.MILD, null);
        TimelineDataPoint early = new TimelineDataPoint(base.minusHours(5), "DOSAGE", "early", null, null,
                null, null);
        TimelineDataPoint middle = new TimelineDataPoint(base, "EVENT", "middle", null, null,
                MedicalEventSeverity.MILD, null);

        List<TimelineDataPoint> original = new ArrayList<>(List.of(late, early, middle));

        TimelineAnalysis analysis = new TimelineAnalysis(
                UUID.randomUUID(),
                base.minusDays(1),
                base.plusDays(1),
                original,
                base
        );

        List<TimelineDataPoint> sorted = analysis.getChronologicalDataPoints();

        assertEquals(3, sorted.size());
        assertSame(early, sorted.get(0));
        assertSame(middle, sorted.get(1));
        assertSame(late, sorted.get(2));

        // original order is untouched
        assertSame(late, analysis.dataPoints().get(0));
        assertSame(early, analysis.dataPoints().get(1));
        assertSame(middle, analysis.dataPoints().get(2));
        assertNotSame(original, sorted);
    }
}
