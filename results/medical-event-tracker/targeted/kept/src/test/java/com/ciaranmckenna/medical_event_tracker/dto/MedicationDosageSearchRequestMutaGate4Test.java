package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationDosageSearchRequestMutaGate4Test {

    @Test
    void sortDirectionDefaultsWhenNullAndIsPreservedWhenProvided() {
        UUID patientId = UUID.randomUUID();

        MedicationDosageSearchRequest defaulted = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);
        assertEquals("DESC", defaulted.sortDirection());

        MedicationDosageSearchRequest explicit = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, "ASC");
        assertEquals("ASC", explicit.sortDirection());
    }
}
