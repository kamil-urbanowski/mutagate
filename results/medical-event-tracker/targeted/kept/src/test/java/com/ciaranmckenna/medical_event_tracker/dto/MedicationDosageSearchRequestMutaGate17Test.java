package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate17Test {

    @Test
    void isValidDateRangeReturnsTrueWhenOneOrBothDatesAreMissing() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime date = LocalDateTime.of(2024, 1, 1, 12, 0);

        MedicationDosageSearchRequest noDates = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);
        MedicationDosageSearchRequest onlyStart = new MedicationDosageSearchRequest(
                patientId, null, null, null, date, null, null, null, null, null);
        MedicationDosageSearchRequest onlyEnd = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, date, null, null, null, null);

        assertTrue(noDates.isValidDateRange());
        assertTrue(onlyStart.isValidDateRange());
        assertTrue(onlyEnd.isValidDateRange());
    }
}
