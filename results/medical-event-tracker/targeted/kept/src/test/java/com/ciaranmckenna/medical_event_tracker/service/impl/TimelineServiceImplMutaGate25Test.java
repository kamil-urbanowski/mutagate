package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate25Test {

    @Test
    void identifyTimelinePatterns_withEmptyInput_returnsMutableEmptyList() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        List<String> patterns = service.identifyTimelinePatterns(new ArrayList<TimelineDataPoint>());

        assertNotNull(patterns);
        assertTrue(patterns.isEmpty());
        assertEquals(ArrayList.class, patterns.getClass());
        assertDoesNotThrow(() -> patterns.add("extra"));
        assertEquals(1, patterns.size());
    }
}
