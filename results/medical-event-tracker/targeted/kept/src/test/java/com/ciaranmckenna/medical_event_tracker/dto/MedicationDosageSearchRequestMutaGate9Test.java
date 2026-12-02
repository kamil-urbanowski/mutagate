package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate9Test {

    @Test
    void hasFiltersDependsOnSchedulesAlone() {
        MedicationDosageSearchRequest withSchedules = new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, List.of(DosageSchedule.AM), null, null, null,
                null, null, null, null);
        assertTrue(withSchedules.hasFilters());

        MedicationDosageSearchRequest emptySchedules = new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, List.of(), null, null, null,
                null, null, null, null);
        assertFalse(emptySchedules.hasFilters());

        MedicationDosageSearchRequest nullSchedules = new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, null, null,
                null, null, null, null);
        assertFalse(nullSchedules.hasFilters());
    }
}
