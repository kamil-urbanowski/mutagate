package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageControllerMutaGate9Test {

    @Test
    void getMedicationDosagesByPatientIdReturnsMappedResponses() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        UUID dosageId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        MedicationDosage dosage = new MedicationDosage(patientId, medicationId, time,
                new BigDecimal("2.5"), "mg", DosageSchedule.AM, true, "note");
        dosage.setId(dosageId);

        UUID[] captured = new UUID[1];
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getName().equals("getMedicationDosagesByPatientId")) {
                captured[0] = (UUID) args[0];
                return List.of(dosage);
            }
            throw new UnsupportedOperationException(method.getName());
        };
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                handler);

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<List<MedicationDosageResponse>> result =
                controller.getMedicationDosagesByPatientId(patientId);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(patientId, captured[0]);
        List<MedicationDosageResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(1, body.size());
        MedicationDosageResponse r = body.get(0);
        assertEquals(dosageId, r.id());
        assertEquals(patientId, r.patientId());
        assertEquals(medicationId, r.medicationId());
        assertEquals(time, r.administrationTime());
        assertEquals(new BigDecimal("2.5"), r.dosageAmount());
        assertEquals("mg", r.dosageUnit());
        assertEquals(DosageSchedule.AM, r.schedule());
        assertEquals(true, r.administered());
        assertEquals("note", r.notes());
    }
}
