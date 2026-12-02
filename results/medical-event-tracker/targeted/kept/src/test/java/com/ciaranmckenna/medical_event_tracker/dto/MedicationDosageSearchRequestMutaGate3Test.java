package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationDosageSearchRequestMutaGate3Test {

    @Test
    void sortByDefaultsWhenNullAndIsPreservedWhenProvided() {
        UUID patientId = UUID.randomUUID();

        MedicationDosageSearchRequest defaulted = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);
        assertEquals("administrationTime", defaulted.sortBy());

        MedicationDosageSearchRequest custom = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, "medicationName", null);
        assertEquals("medicationName", custom.sortBy());
    }
}
