package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate33Test {

    @Test
    void updateMedicationDosagePassesFullyMappedEntityToService() {
        AtomicReference<MedicationDosage> captured = new AtomicReference<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("updateMedicationDosage")) {
                        MedicationDosage arg = (MedicationDosage) args[0];
                        captured.set(arg);
                        return arg;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 5, 6, 7, 8, 9);
        BigDecimal amount = new BigDecimal("12.5");

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id, patientId, medicationId, time, amount, "mg", DosageSchedule.PM, true, "some notes");

        ResponseEntity<MedicationDosageResponse> response = controller.updateMedicationDosage(id, request);

        MedicationDosage passed = captured.get();
        assertNotNull(passed);
        assertEquals(id, passed.getId());
        assertEquals(patientId, passed.getPatientId());
        assertEquals(medicationId, passed.getMedicationId());
        assertEquals(time, passed.getAdministrationTime());
        assertEquals(amount, passed.getDosageAmount());
        assertEquals("mg", passed.getDosageUnit());
        assertEquals(DosageSchedule.PM, passed.getSchedule());
        assertTrue(passed.isAdministered());
        assertEquals("some notes", passed.getNotes());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(id, response.getBody().id());
        assertEquals(patientId, response.getBody().patientId());
    }
}
