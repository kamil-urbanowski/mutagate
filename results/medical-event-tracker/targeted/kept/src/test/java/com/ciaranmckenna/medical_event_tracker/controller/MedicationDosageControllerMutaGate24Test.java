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

class MedicationDosageControllerMutaGate24Test {

    @Test
    void updateMedicationDosagePassesRequestIdToServiceEntity() {
        AtomicReference<MedicationDosage> captured = new AtomicReference<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("updateMedicationDosage")) {
                        MedicationDosage dosage = (MedicationDosage) args[0];
                        captured.set(dosage);
                        return dosage;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id, patientId, medicationId, time, new BigDecimal("2.5"),
                "mg", DosageSchedule.AM, true, "some notes");

        ResponseEntity<MedicationDosageResponse> response =
                controller.updateMedicationDosage(id, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(captured.get());
        assertEquals(id, captured.get().getId());
        assertEquals(patientId, captured.get().getPatientId());
        assertNotNull(response.getBody());
        assertEquals(id, response.getBody().id());
    }
}
