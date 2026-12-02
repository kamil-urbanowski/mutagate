package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate11Test {

    @Test
    void hasFiltersReflectsSchedulesCriterion() {
        UUID patientId = UUID.randomUUID();

        MedicationDosageSearchRequest onlySchedules = new MedicationDosageSearchRequest(
                patientId, null, List.of(DosageSchedule.AM), null, null, null, null, null, null, null);
        assertTrue(onlySchedules.hasFilters());

        MedicationDosageSearchRequest emptySchedules = new MedicationDosageSearchRequest(
                patientId, null, List.of(), null, null, null, null, null, null, null);
        assertFalse(emptySchedules.hasFilters());

        MedicationDosageSearchRequest noFilters = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);
        assertFalse(noFilters.hasFilters());
    }
}
