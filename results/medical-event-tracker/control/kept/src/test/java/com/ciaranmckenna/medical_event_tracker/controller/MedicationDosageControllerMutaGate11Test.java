package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.exception.MedicationDosageNotFoundException;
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

class MedicationDosageControllerMutaGate11Test {

    @Test
    void deleteReturnsNoContentWhenDeletedAndNotFoundWhenServiceThrows() {
        UUID existingId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        List<String> calls = new ArrayList<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("deleteMedicationDosage")) {
                        UUID id = (UUID) args[0];
                        calls.add(method.getName() + ":" + id);
                        if (id.equals(missingId)) {
                            throw new MedicationDosageNotFoundException(id);
                        }
                        return null;
                    }
                    calls.add("unexpected:" + method.getName());
                    return null;
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<Void> deleted = controller.deleteMedicationDosage(existingId);
        assertEquals(HttpStatus.NO_CONTENT, deleted.getStatusCode());
        assertNull(deleted.getBody());

        ResponseEntity<Void> notFound = controller.deleteMedicationDosage(missingId);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertNull(notFound.getBody());

        assertEquals(
                List.of("deleteMedicationDosage:" + existingId, "deleteMedicationDosage:" + missingId),
                calls);
    }
}
