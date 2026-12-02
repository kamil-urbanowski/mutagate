package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationDosageControllerMutaGate2Test {

    @Test
    void deleteMedicationDosageDelegatesToServiceAndReturnsNoContent() {
        List<Object> deletedIds = new ArrayList<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("deleteMedicationDosage")) {
                        deletedIds.add(args[0]);
                    }
                    return null;
                });

        MedicationDosageController controller = new MedicationDosageController(service);
        UUID id = UUID.randomUUID();

        ResponseEntity<Void> response = controller.deleteMedicationDosage(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        assertEquals(1, deletedIds.size());
        assertEquals(id, deletedIds.get(0));
    }
}
