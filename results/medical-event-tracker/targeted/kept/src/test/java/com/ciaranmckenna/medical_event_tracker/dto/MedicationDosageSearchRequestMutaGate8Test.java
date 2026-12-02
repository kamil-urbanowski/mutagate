package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate8Test {

    @Test
    void hasFiltersReflectsSchedulesOnly() {
        UUID patientId = UUID.randomUUID();

        MedicationDosageSearchRequest withSchedules = new MedicationDosageSearchRequest(
                patientId, null, List.of(DosageSchedule.AM), null, null, null,
                null, null, null, null);
        assertTrue(withSchedules.hasFilters());

        MedicationDosageSearchRequest emptySchedules = new MedicationDosageSearchRequest(
                patientId, null, List.of(), null, null, null,
                null, null, null, null);
        assertFalse(emptySchedules.hasFilters());

        MedicationDosageSearchRequest nullSchedules = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null,
                null, null, null, null);
        assertFalse(nullSchedules.hasFilters());
    }
}
