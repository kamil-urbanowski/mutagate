package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicalEventSearchRequestMutaGate1Test {

    @Test
    void hasFilters_coversBlankTextEmptyListsAndIndividualFilters() {
        UUID patientId = UUID.randomUUID();

        // Whitespace-only search text is not a filter
        assertFalse(new MedicalEventSearchRequest(
                patientId, "   \t ", null, null, null, null, null, null, null, null, null).hasFilters());

        // Empty search text is not a filter
        assertFalse(new MedicalEventSearchRequest(
                patientId, "", null, null, null, null, null, null, null, null, null).hasFilters());

        // Empty lists are not filters
        assertFalse(new MedicalEventSearchRequest(
                patientId, null, List.of(), List.of(), List.of(), null, null, null, null, null, null).hasFilters());

        // Blank text plus empty lists together is still no filter
        assertFalse(new MedicalEventSearchRequest(
                patientId, " ", List.of(), List.of(), List.of(), null, null, 2, 50, "title", "ASC").hasFilters());

        // Severities alone
        assertTrue(new MedicalEventSearchRequest(
                patientId, null, null, List.of(MedicalEventSeverity.CRITICAL), null, null, null, null, null, null, null).hasFilters());

        // Medication IDs alone
        assertTrue(new MedicalEventSearchRequest(
                patientId, null, null, null, List.of(UUID.randomUUID()), null, null, null, null, null, null).hasFilters());

        // End date alone
        assertTrue(new MedicalEventSearchRequest(
                patientId, null, null, null, null, null, LocalDateTime.now(), null, null, null, null).hasFilters());

        // Text with surrounding whitespace but real content
        assertTrue(new MedicalEventSearchRequest(
                patientId, "  fever  ", null, null, null, null, null, null, null, null, null).hasFilters());

        // Blank text but a non-empty category list
        assertTrue(new MedicalEventSearchRequest(
                patientId, "  ", List.of(MedicalEventCategory.EMERGENCY), null, null, null, null, null, null, null, null).hasFilters());

        // Patient ID and pagination/sort settings alone are not filters
        assertFalse(new MedicalEventSearchRequest(
                patientId, null, null, null, null, null, null, 5, 100, "severity", "ASC").hasFilters());
    }
}
