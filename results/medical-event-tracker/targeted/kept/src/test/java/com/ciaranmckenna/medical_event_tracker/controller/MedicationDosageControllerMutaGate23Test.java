package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationDosageRequest;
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
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate23Test {

    @Test
    void createMedicationDosagePassesMappedEntityToServiceAndReturnsResponse() {
        AtomicReference<MedicationDosage> captured = new AtomicReference<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("createMedicationDosage")) {
                        captured.set((MedicationDosage) args[0]);
                        return args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId, medicationId, time, new BigDecimal("2.5"), "mg",
                DosageSchedule.PM, true, "some notes");

        ResponseEntity<MedicationDosageResponse> result = controller.createMedicationDosage(request);

        MedicationDosage entity = captured.get();
        assertNotNull(entity);
        assertEquals(patientId, entity.getPatientId());
        assertEquals(medicationId, entity.getMedicationId());
        assertEquals(time, entity.getAdministrationTime());
        assertEquals(new BigDecimal("2.5"), entity.getDosageAmount());
        assertEquals("mg", entity.getDosageUnit());
        assertEquals(DosageSchedule.PM, entity.getSchedule());
        assertTrue(entity.isAdministered());
        assertEquals("some notes", entity.getNotes());

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        MedicationDosageResponse body = result.getBody();
        assertNotNull(body);
        assertEquals(patientId, body.patientId());
        assertEquals(medicationId, body.medicationId());
        assertEquals("mg", body.dosageUnit());
    }
}
