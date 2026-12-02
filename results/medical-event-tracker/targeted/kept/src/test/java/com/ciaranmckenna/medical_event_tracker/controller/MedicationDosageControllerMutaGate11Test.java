package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate11Test {

    @Test
    void getMissedDosagesUsesProvidedCutoffOrFallsBackToNow() {
        List<Object[]> calls = new ArrayList<>();
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMissedDosages")) {
                        calls.add(args);
                        return new ArrayList<MedicationDosage>();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);
        UUID patientId = UUID.randomUUID();

        // Provided cutoff must be passed through unchanged
        LocalDateTime provided = LocalDateTime.of(2020, 1, 2, 3, 4, 5);
        ResponseEntity<List<MedicationDosageResponse>> first =
                controller.getMissedDosages(patientId, provided);

        assertEquals(HttpStatus.OK, first.getStatusCode());
        assertEquals(1, calls.size());
        assertEquals(patientId, calls.get(0)[0]);
        assertEquals(provided, calls.get(0)[1]);

        // Null cutoff must fall back to the current time
        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<List<MedicationDosageResponse>> second =
                controller.getMissedDosages(patientId, null);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(HttpStatus.OK, second.getStatusCode());
        assertEquals(2, calls.size());
        LocalDateTime used = (LocalDateTime) calls.get(1)[1];
        assertNotNull(used);
        assertFalse(used.isBefore(before));
        assertTrue(!used.isAfter(after));
    }
}
