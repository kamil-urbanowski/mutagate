package com.ciaranmckenna.medical_event_tracker.controller;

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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageControllerMutaGate12Test {

    @Test
    void getMissedDosagesReturnsOkResponseWithMappedBody() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        UUID dosageId = UUID.randomUUID();
        LocalDateTime cutoff = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        LocalDateTime adminTime = LocalDateTime.of(2024, 1, 1, 8, 0);

        MedicationDosage dosage = new MedicationDosage(patientId, medicationId, adminTime,
                new BigDecimal("2.5"), "mg", DosageSchedule.AM);
        dosage.setId(dosageId);

        List<Object[]> calls = new ArrayList<>();
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMissedDosages")) {
                        calls.add(args);
                        return List.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<List<MedicationDosageResponse>> response =
                controller.getMissedDosages(patientId, cutoff);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<MedicationDosageResponse> body = response.getBody();
        assertNotNull(body);
        assertEquals(1, body.size());
        assertEquals(dosageId, body.get(0).id());
        assertEquals(patientId, body.get(0).patientId());
        assertEquals(medicationId, body.get(0).medicationId());
        assertEquals("mg", body.get(0).dosageUnit());
        assertEquals(1, calls.size());
        assertEquals(patientId, calls.get(0)[0]);
        assertEquals(cutoff, calls.get(0)[1]);
    }
}
