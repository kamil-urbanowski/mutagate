package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.exception.MedicationDosageNotFoundException;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate7Test {

    @Test
    void markDosageAsAdministeredMapsServiceResultAndHandlesNotFound() {
        UUID existingId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime adminTime = LocalDateTime.of(2024, 3, 4, 5, 6, 7);
        LocalDateTime createdAt = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 3, 4, 5, 7, 8);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(existingId);
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(adminTime);
        dosage.setDosageAmount(new BigDecimal("2.500"));
        dosage.setDosageUnit("mg");
        dosage.setSchedule(DosageSchedule.BEDTIME);
        dosage.setAdministered(true);
        dosage.setNotes("given with water");
        dosage.setCreatedAt(createdAt);
        dosage.setUpdatedAt(updatedAt);

        List<UUID> calledWith = new ArrayList<>();
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("markDosageAsAdministered")) {
                        UUID id = (UUID) args[0];
                        calledWith.add(id);
                        if (id.equals(missingId)) {
                            throw new MedicationDosageNotFoundException(id);
                        }
                        return dosage;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<MedicationDosageResponse> ok = controller.markDosageAsAdministered(existingId);
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        MedicationDosageResponse body = ok.getBody();
        assertNotNull(body);
        assertEquals(existingId, body.id());
        assertEquals(patientId, body.patientId());
        assertEquals(medicationId, body.medicationId());
        assertEquals(adminTime, body.administrationTime());
        assertEquals(new BigDecimal("2.500"), body.dosageAmount());
        assertEquals("mg", body.dosageUnit());
        assertEquals(DosageSchedule.BEDTIME, body.schedule());
        assertTrue(body.administered());
        assertEquals("given with water", body.notes());
        assertEquals(createdAt, body.createdAt());
        assertEquals(updatedAt, body.updatedAt());

        ResponseEntity<MedicationDosageResponse> notFound = controller.markDosageAsAdministered(missingId);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertNull(notFound.getBody());

        assertEquals(List.of(existingId, missingId), calledWith);
    }
}
