package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.*;
import com.ciaranmckenna.medical_event_tracker.entity.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapperServiceImplMutaGate3Test {

    @Test
    void mapToResponseCopiesEveryDosageFieldWithoutSanitizing() {
        MapperServiceImpl mapper = new MapperServiceImpl(null);

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.of(2024, 3, 5, 8, 30);
        LocalDateTime createdAt = LocalDateTime.of(2024, 3, 5, 9, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 3, 6, 10, 15);
        BigDecimal amount = new BigDecimal("12.345");
        DosageSchedule schedule = DosageSchedule.values()[0];
        String notes = "<b>raw & unsanitized</b> notes";

        MedicationDosage entity = new MedicationDosage();
        entity.setId(id);
        entity.setPatientId(patientId);
        entity.setMedicationId(medicationId);
        entity.setAdministrationTime(administrationTime);
        entity.setDosageAmount(amount);
        entity.setDosageUnit("mg");
        entity.setSchedule(schedule);
        entity.setAdministered(true);
        entity.setNotes(notes);
        entity.setCreatedAt(createdAt);
        entity.setUpdatedAt(updatedAt);

        MedicationDosageResponse response = mapper.mapToResponse(entity);

        assertEquals(id, response.id());
        assertEquals(patientId, response.patientId());
        assertEquals(medicationId, response.medicationId());
        assertEquals(administrationTime, response.administrationTime());
        assertEquals(amount, response.dosageAmount());
        assertEquals("mg", response.dosageUnit());
        assertSame(schedule, response.schedule());
        assertTrue(response.administered());
        assertEquals(notes, response.notes());
        assertEquals(createdAt, response.createdAt());
        assertEquals(updatedAt, response.updatedAt());
    }
}
