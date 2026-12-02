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
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate4Test {

    @Test
    void returnsMappedDosagesInOrderAndPassesIdsToService() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time1 = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        LocalDateTime time2 = LocalDateTime.of(2024, 2, 3, 4, 5, 6);
        LocalDateTime created = LocalDateTime.of(2023, 1, 1, 0, 0);
        LocalDateTime updated = LocalDateTime.of(2023, 1, 2, 0, 0);

        MedicationDosage d1 = new MedicationDosage(patientId, medicationId, time1,
                new BigDecimal("2.5"), "mg", DosageSchedule.AM, true, "first");
        UUID id1 = UUID.randomUUID();
        d1.setId(id1);
        d1.setCreatedAt(created);
        d1.setUpdatedAt(updated);

        MedicationDosage d2 = new MedicationDosage(patientId, medicationId, time2,
                new BigDecimal("10"), "ml", DosageSchedule.BEDTIME, false, null);
        UUID id2 = UUID.randomUUID();
        d2.setId(id2);

        List<UUID> captured = new ArrayList<>();
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicationDosagesByPatientIdAndMedicationId")) {
                        captured.add((UUID) args[0]);
                        captured.add((UUID) args[1]);
                        return List.of(d1, d2);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);
        ResponseEntity<List<MedicationDosageResponse>> result =
                controller.getMedicationDosagesByPatientAndMedication(patientId, medicationId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(List.of(patientId, medicationId), captured);
        List<MedicationDosageResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());

        MedicationDosageResponse r1 = body.get(0);
        assertEquals(id1, r1.id());
        assertEquals(patientId, r1.patientId());
        assertEquals(medicationId, r1.medicationId());
        assertEquals(time1, r1.administrationTime());
        assertEquals(new BigDecimal("2.5"), r1.dosageAmount());
        assertEquals("mg", r1.dosageUnit());
        assertEquals(DosageSchedule.AM, r1.schedule());
        assertTrue(r1.administered());
        assertEquals("first", r1.notes());
        assertEquals(created, r1.createdAt());
        assertEquals(updated, r1.updatedAt());

        MedicationDosageResponse r2 = body.get(1);
        assertEquals(id2, r2.id());
        assertEquals(time2, r2.administrationTime());
        assertEquals(new BigDecimal("10"), r2.dosageAmount());
        assertEquals("ml", r2.dosageUnit());
        assertEquals(DosageSchedule.BEDTIME, r2.schedule());
        assertEquals(false, r2.administered());
        assertEquals(null, r2.notes());
    }
}
