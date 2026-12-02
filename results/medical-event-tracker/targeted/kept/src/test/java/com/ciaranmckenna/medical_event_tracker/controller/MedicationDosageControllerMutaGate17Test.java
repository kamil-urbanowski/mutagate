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

class MedicationDosageControllerMutaGate17Test {

    @Test
    void createMedicationDosagePassesAdministrationTimeToServiceAndResponse() {
        AtomicReference<MedicationDosage> captured = new AtomicReference<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("createMedicationDosage")) {
                        MedicationDosage dosage = (MedicationDosage) args[0];
                        captured.set(dosage);
                        return dosage;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.of(2024, 3, 15, 8, 30, 0);

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId,
                medicationId,
                administrationTime,
                new BigDecimal("2.5"),
                "mg",
                DosageSchedule.AM,
                true,
                "note");

        ResponseEntity<MedicationDosageResponse> result = controller.createMedicationDosage(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(captured.get());
        assertEquals(administrationTime, captured.get().getAdministrationTime());
        MedicationDosageResponse body = result.getBody();
        assertNotNull(body);
        assertEquals(administrationTime, body.administrationTime());
    }
}
