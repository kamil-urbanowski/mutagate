package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapperServiceImplMutaGate35Test {

    @Test
    void mapToResponseCopiesAllFieldsFromMedicationDosage() {
        MapperServiceImpl mapper = new MapperServiceImpl(null);

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.of(2024, 3, 5, 8, 30);
        LocalDateTime createdAt = LocalDateTime.of(2024, 3, 5, 9, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 3, 6, 10, 15);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(id);
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(administrationTime);
        dosage.setDosageAmount(new BigDecimal("2.500"));
        dosage.setDosageUnit("mg");
        dosage.setAdministered(true);
        dosage.setNotes("taken with food");
        dosage.setCreatedAt(createdAt);
        dosage.setUpdatedAt(updatedAt);

        MedicationDosageResponse response = mapper.mapToResponse(dosage);

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals(patientId, response.patientId());
        assertEquals(medicationId, response.medicationId());
        assertEquals(administrationTime, response.administrationTime());
        assertEquals(new BigDecimal("2.500"), response.dosageAmount());
        assertEquals("mg", response.dosageUnit());
        assertEquals(dosage.getSchedule(), response.schedule());
        assertTrue(response.administered());
        assertEquals("taken with food", response.notes());
        assertEquals(createdAt, response.createdAt());
        assertEquals(updatedAt, response.updatedAt());
    }
}
