package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.exception.MedicationDosageNotFoundException;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationDosageControllerMutaGate38Test {

    @Test
    void updateMedicationDosageReturnsNotFoundResponseWhenServiceThrowsNotFound() {
        UUID id = UUID.randomUUID();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if ("updateMedicationDosage".equals(method.getName())) {
                        throw new MedicationDosageNotFoundException(id);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.now().minusHours(1),
                new BigDecimal("5.0"),
                "mg",
                DosageSchedule.AM,
                false,
                "notes");

        ResponseEntity<MedicationDosageResponse> response = controller.updateMedicationDosage(id, request);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }
}
