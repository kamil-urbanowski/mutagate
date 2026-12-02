package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardSummaryMutaGate1Test {

    private DashboardSummary summaryWith(Map<MedicalEventCategory, Long> categories) {
        return new DashboardSummary(
                UUID.randomUUID(),
                10L,
                5L,
                categories,
                Map.<MedicalEventSeverity, Long>of(),
                2L,
                LocalDateTime.now()
        );
    }

    @Test
    void getMostCommonEventCategory_coversNullEmptySingleAndMaxSelection() {
        // null map
        assertNull(summaryWith(null).getMostCommonEventCategory());

        // empty map
        assertNull(summaryWith(new HashMap<>()).getMostCommonEventCategory());

        // single entry
        Map<MedicalEventCategory, Long> single = new EnumMap<>(MedicalEventCategory.class);
        single.put(MedicalEventCategory.TEST, 1L);
        assertEquals(MedicalEventCategory.TEST, summaryWith(single).getMostCommonEventCategory());

        // maximum is in the middle, not first or last by enum order
        Map<MedicalEventCategory, Long> middle = new EnumMap<>(MedicalEventCategory.class);
        middle.put(MedicalEventCategory.SYMPTOM, 3L);
        middle.put(MedicalEventCategory.APPOINTMENT, 50L);
        middle.put(MedicalEventCategory.ADVERSE_REACTION, 7L);
        middle.put(MedicalEventCategory.EMERGENCY, 20L);
        assertEquals(MedicalEventCategory.APPOINTMENT, summaryWith(middle).getMostCommonEventCategory());

        // maximum is the last enum entry
        Map<MedicalEventCategory, Long> last = new EnumMap<>(MedicalEventCategory.class);
        last.put(MedicalEventCategory.SYMPTOM, 1L);
        last.put(MedicalEventCategory.MEDICATION, 2L);
        last.put(MedicalEventCategory.ADVERSE_REACTION, 9L);
        assertEquals(MedicalEventCategory.ADVERSE_REACTION, summaryWith(last).getMostCommonEventCategory());

        // maximum is the first enum entry
        Map<MedicalEventCategory, Long> first = new EnumMap<>(MedicalEventCategory.class);
        first.put(MedicalEventCategory.SYMPTOM, 100L);
        first.put(MedicalEventCategory.MEDICATION, 2L);
        first.put(MedicalEventCategory.TEST, 99L);
        assertEquals(MedicalEventCategory.SYMPTOM, summaryWith(first).getMostCommonEventCategory());

        // zero counts alongside a positive count
        Map<MedicalEventCategory, Long> zeros = new EnumMap<>(MedicalEventCategory.class);
        zeros.put(MedicalEventCategory.SYMPTOM, 0L);
        zeros.put(MedicalEventCategory.OBSERVATION, 4L);
        zeros.put(MedicalEventCategory.TEST, 0L);
        assertEquals(MedicalEventCategory.OBSERVATION, summaryWith(zeros).getMostCommonEventCategory());
    }
}
