package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate34Test {

    @Test
    void getMedicationDosageByIdMapsAllEntityFieldsToResponse() {
        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.of(2024, 5, 6, 7, 8, 9);
        LocalDateTime createdAt = LocalDateTime.of(2024, 5, 1, 1, 2, 3);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 5, 2, 4, 5, 6);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(id);
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(administrationTime);
        dosage.setDosageAmount(new BigDecimal("2.500"));
        dosage.setDosageUnit("mg");
        dosage.setSchedule(DosageSchedule.PM);
        dosage.setAdministered(true);
        dosage.setNotes("some notes");
        dosage.setCreatedAt(createdAt);
        dosage.setUpdatedAt(updatedAt);

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicationDosageById")) {
                        return Optional.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<MedicationDosageResponse> result = controller.getMedicationDosageById(id);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        MedicationDosageResponse body = result.getBody();
        assertNotNull(body);
        assertEquals(id, body.id());
        assertEquals(patientId, body.patientId());
        assertEquals(medicationId, body.medicationId());
        assertEquals(administrationTime, body.administrationTime());
        assertEquals(new BigDecimal("2.500"), body.dosageAmount());
        assertEquals("mg", body.dosageUnit());
        assertEquals(DosageSchedule.PM, body.schedule());
        assertTrue(body.administered());
        assertEquals("some notes", body.notes());
        assertEquals(createdAt, body.createdAt());
        assertEquals(updatedAt, body.updatedAt());
    }
}
