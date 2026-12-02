package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.service.MedicationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationControllerMutaGate4Test {

    @Test
    void deleteMedicationReturnsNoContentResponseAndDelegatesToService() {
        UUID id = UUID.randomUUID();
        List<UUID> deleted = new ArrayList<>();

        MedicationService service = (MedicationService) Proxy.newProxyInstance(
                MedicationService.class.getClassLoader(),
                new Class<?>[] {MedicationService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("deleteMedication")) {
                        deleted.add((UUID) args[0]);
                    }
                    return null;
                });

        MedicationController controller = new MedicationController(service);

        ResponseEntity<Void> response = controller.deleteMedication(id);

        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        assertEquals(List.of(id), deleted);
    }
}
