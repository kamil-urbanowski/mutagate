package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationDosageSearchRequestMutaGate1Test {

    @Test
    void pageDefaultsToZeroWhenNullAndIsPreservedWhenProvided() {
        UUID patientId = UUID.randomUUID();

        MedicationDosageSearchRequest defaulted = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);
        assertEquals(0, defaulted.page());

        MedicationDosageSearchRequest provided = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, 5, null, null, null);
        assertEquals(5, provided.page());
    }
}
