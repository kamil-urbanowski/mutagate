package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationDosageControllerMutaGate6Test {

    @Test
    void getMedicationDosageByIdReturnsNotFoundWhenMissing() {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getName().equals("getMedicationDosageById")) {
                return Optional.<MedicationDosage>empty();
            }
            throw new UnsupportedOperationException(method.getName());
        };
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                handler);

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<MedicationDosageResponse> response =
                controller.getMedicationDosageById(UUID.randomUUID());

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }
}
