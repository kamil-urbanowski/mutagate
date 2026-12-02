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
import java.util.concurrent.atomic.AtomicReference;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageControllerMutaGate15Test {

    @Test
    void createMedicationDosagePassesPatientIdToServiceAndResponse() {
        AtomicReference<MedicationDosage> captured = new AtomicReference<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("createMedicationDosage")) {
                        MedicationDosage d = (MedicationDosage) args[0];
                        captured.set(d);
                        return d;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId, medicationId, time, new BigDecimal("2.5"), "mg",
                DosageSchedule.AM, true, "note");

        ResponseEntity<MedicationDosageResponse> response = controller.createMedicationDosage(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(captured.get());
        assertEquals(patientId, captured.get().getPatientId());
        assertNotNull(response.getBody());
        assertEquals(patientId, response.getBody().patientId());
    }
}
