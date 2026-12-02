package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate14Test {

    @Test
    void getUpcomingDosagesReturnsOkResponseWithMappedBody() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.now().plusHours(2);

        MedicationDosage dosage = new MedicationDosage(patientId, medicationId, administrationTime,
                new BigDecimal("2.5"), "mg", DosageSchedule.AM, false, "take with food");

        List<UUID> capturedPatientIds = new ArrayList<>();
        List<LocalDateTime> capturedTimes = new ArrayList<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getUpcomingDosages")) {
                        capturedPatientIds.add((UUID) args[0]);
                        capturedTimes.add((LocalDateTime) args[1]);
                        capturedTimes.add((LocalDateTime) args[2]);
                        return List.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<List<MedicationDosageResponse>> response =
                controller.getUpcomingDosages(patientId, 24);

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        List<MedicationDosageResponse> body = response.getBody();
        assertNotNull(body);
        assertEquals(1, body.size());
        MedicationDosageResponse item = body.get(0);
        assertEquals(patientId, item.patientId());
        assertEquals(medicationId, item.medicationId());
        assertEquals(administrationTime, item.administrationTime());
        assertEquals(new BigDecimal("2.5"), item.dosageAmount());
        assertEquals("mg", item.dosageUnit());
        assertEquals(DosageSchedule.AM, item.schedule());
        assertEquals("take with food", item.notes());

        assertEquals(List.of(patientId), capturedPatientIds);
        assertEquals(2, capturedTimes.size());
        assertTrue(capturedTimes.get(1).isAfter(capturedTimes.get(0)));
    }
}
