package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.exception.MedicationDosageNotFoundException;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationDosageControllerMutaGate4Test {

    @Test
    void deleteReturnsNotFoundWhenServiceThrowsNotFound() {
        UUID id = UUID.randomUUID();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[] {MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("deleteMedicationDosage")) {
                        throw new MedicationDosageNotFoundException("not found");
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<Void> response = controller.deleteMedicationDosage(id);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }
}
