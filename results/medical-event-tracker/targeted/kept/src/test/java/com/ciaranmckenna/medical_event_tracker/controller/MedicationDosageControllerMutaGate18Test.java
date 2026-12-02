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

class MedicationDosageControllerMutaGate18Test {

    @Test
    void createMedicationDosagePassesDosageAmountToService() {
        AtomicReference<MedicationDosage> captured = new AtomicReference<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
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

        BigDecimal amount = new BigDecimal("12.5");
        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 1, 8, 0),
                amount,
                "mg",
                DosageSchedule.AM,
                true,
                "notes");

        ResponseEntity<MedicationDosageResponse> response = controller.createMedicationDosage(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(captured.get());
        assertEquals(amount, captured.get().getDosageAmount());
        assertNotNull(response.getBody());
        assertEquals(amount, response.getBody().dosageAmount());
    }
}
