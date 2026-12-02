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

class MedicationDosageControllerMutaGate6Test {

    @Test
    void getRecentDosagesPassesArgumentsAndMapsAllFieldsInOrder() {
        UUID patientId = UUID.randomUUID();
        int daysBack = 13;

        MedicationDosage first = dosage(DosageSchedule.AM, true, "first note", "mg", "2.5");
        MedicationDosage second = dosage(DosageSchedule.BEDTIME, false, null, "ml", "10");

        List<Object[]> calls = new ArrayList<>();
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getRecentDosages")) {
                        calls.add(args);
                        return List.of(first, second);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<List<MedicationDosageResponse>> result =
                controller.getRecentDosages(patientId, daysBack);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(1, calls.size());
        assertEquals(patientId, calls.get(0)[0]);
        assertEquals(daysBack, calls.get(0)[1]);

        List<MedicationDosageResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());
        assertMapped(first, body.get(0));
        assertMapped(second, body.get(1));
        assertTrue(body.get(0).administered());
        assertEquals(false, body.get(1).administered());
    }

    private static MedicationDosage dosage(DosageSchedule schedule, boolean administered,
                                           String notes, String unit, String amount) {
        MedicationDosage d = new MedicationDosage();
        d.setId(UUID.randomUUID());
        d.setPatientId(UUID.randomUUID());
        d.setMedicationId(UUID.randomUUID());
        d.setAdministrationTime(LocalDateTime.of(2024, 3, 4, 5, 6, 7));
        d.setDosageAmount(new BigDecimal(amount));
        d.setDosageUnit(unit);
        d.setSchedule(schedule);
        d.setAdministered(administered);
        d.setNotes(notes);
        d.setCreatedAt(LocalDateTime.of(2024, 1, 2, 3, 4, 5));
        d.setUpdatedAt(LocalDateTime.of(2024, 2, 3, 4, 5, 6));
        return d;
    }

    private static void assertMapped(MedicationDosage expected, MedicationDosageResponse actual) {
        assertEquals(expected.getId(), actual.id());
        assertEquals(expected.getPatientId(), actual.patientId());
        assertEquals(expected.getMedicationId(), actual.medicationId());
        assertEquals(expected.getAdministrationTime(), actual.administrationTime());
        assertEquals(expected.getDosageAmount(), actual.dosageAmount());
        assertEquals(expected.getDosageUnit(), actual.dosageUnit());
        assertEquals(expected.getSchedule(), actual.schedule());
        assertEquals(expected.isAdministered(), actual.administered());
        assertEquals(expected.getNotes(), actual.notes());
        assertEquals(expected.getCreatedAt(), actual.createdAt());
        assertEquals(expected.getUpdatedAt(), actual.updatedAt());
    }
}
