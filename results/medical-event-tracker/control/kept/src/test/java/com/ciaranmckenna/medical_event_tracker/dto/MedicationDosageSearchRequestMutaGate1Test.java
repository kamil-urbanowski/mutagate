package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSearchRequestMutaGate1Test {

    @Test
    void compactConstructorAppliesDefaultsOnlyToNullValuesAndPreservesOthers() {
        UUID patientId = UUID.randomUUID();
        List<UUID> medicationIds = List.of(UUID.randomUUID());
        List<DosageSchedule> schedules = List.of(DosageSchedule.AM, DosageSchedule.PM);
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 2, 8, 0);

        // All nulls: defaults applied, other fields untouched
        MedicationDosageSearchRequest defaults = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);

        assertEquals(0, defaults.page());
        assertEquals(20, defaults.size());
        assertEquals("administrationTime", defaults.sortBy());
        assertEquals("DESC", defaults.sortDirection());
        assertEquals(patientId, defaults.patientId());
        assertNull(defaults.medicationIds());
        assertNull(defaults.schedules());
        assertNull(defaults.administered());
        assertNull(defaults.startDate());
        assertNull(defaults.endDate());

        // Explicit values: preserved, not overwritten by defaults
        MedicationDosageSearchRequest explicit = new MedicationDosageSearchRequest(
                patientId, medicationIds, schedules, Boolean.TRUE, start, end,
                3, 50, "dosage", "ASC");

        assertEquals(3, explicit.page());
        assertEquals(50, explicit.size());
        assertEquals("dosage", explicit.sortBy());
        assertEquals("ASC", explicit.sortDirection());
        assertSame(medicationIds, explicit.medicationIds());
        assertSame(schedules, explicit.schedules());
        assertEquals(Boolean.TRUE, explicit.administered());
        assertEquals(start, explicit.startDate());
        assertEquals(end, explicit.endDate());

        // Explicit zero page is preserved (not treated as missing)
        MedicationDosageSearchRequest zeroPage = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, 0, 1, null, null);
        assertEquals(0, zeroPage.page());
        assertEquals(1, zeroPage.size());
        assertEquals("administrationTime", zeroPage.sortBy());
        assertEquals("DESC", zeroPage.sortDirection());

        // Mixed: each field defaults independently
        MedicationDosageSearchRequest mixed = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, 10, "name", null);
        assertEquals(0, mixed.page());
        assertEquals(10, mixed.size());
        assertEquals("name", mixed.sortBy());
        assertEquals("DESC", mixed.sortDirection());
    }
}
