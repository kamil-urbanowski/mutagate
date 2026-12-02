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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate3Test {

    private static class Recorder {
        final List<Object[]> calls = new ArrayList<>();
        List<MedicationDosage> toReturn = new ArrayList<>();
    }

    private MedicationDosageService stub(Recorder recorder) {
        return (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMissedDosages")) {
                        recorder.calls.add(args);
                        return recorder.toReturn;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    private MedicationDosage dosage(UUID patientId, String unit, boolean administered, String notes) {
        MedicationDosage d = new MedicationDosage();
        d.setId(UUID.randomUUID());
        d.setPatientId(patientId);
        d.setMedicationId(UUID.randomUUID());
        d.setAdministrationTime(LocalDateTime.of(2024, 3, 4, 8, 30));
        d.setDosageAmount(new BigDecimal("2.500"));
        d.setDosageUnit(unit);
        d.setSchedule(DosageSchedule.PM);
        d.setAdministered(administered);
        d.setNotes(notes);
        d.setCreatedAt(LocalDateTime.of(2024, 3, 1, 1, 2));
        d.setUpdatedAt(LocalDateTime.of(2024, 3, 2, 3, 4));
        return d;
    }

    @Test
    void getMissedDosagesPassesCutoffAndMapsAllFields() {
        Recorder recorder = new Recorder();
        MedicationDosageController controller = new MedicationDosageController(stub(recorder));
        UUID patientId = UUID.randomUUID();

        MedicationDosage first = dosage(patientId, "mg", false, "first note");
        MedicationDosage second = dosage(patientId, "ml", true, null);
        recorder.toReturn = List.of(first, second);

        LocalDateTime cutoff = LocalDateTime.of(2024, 5, 6, 7, 8, 9);
        ResponseEntity<List<MedicationDosageResponse>> result =
                controller.getMissedDosages(patientId, cutoff);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(1, recorder.calls.size());
        assertEquals(patientId, recorder.calls.get(0)[0]);
        assertSame(cutoff, recorder.calls.get(0)[1]);

        List<MedicationDosageResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());

        MedicationDosageResponse r1 = body.get(0);
        assertEquals(first.getId(), r1.id());
        assertEquals(patientId, r1.patientId());
        assertEquals(first.getMedicationId(), r1.medicationId());
        assertEquals(first.getAdministrationTime(), r1.administrationTime());
        assertEquals(new BigDecimal("2.500"), r1.dosageAmount());
        assertEquals("mg", r1.dosageUnit());
        assertEquals(DosageSchedule.PM, r1.schedule());
        assertFalse(r1.administered());
        assertEquals("first note", r1.notes());
        assertEquals(first.getCreatedAt(), r1.createdAt());
        assertEquals(first.getUpdatedAt(), r1.updatedAt());

        MedicationDosageResponse r2 = body.get(1);
        assertEquals(second.getId(), r2.id());
        assertEquals("ml", r2.dosageUnit());
        assertTrue(r2.administered());
        assertEquals(null, r2.notes());

        // Null cutoff defaults to the current time
        recorder.calls.clear();
        recorder.toReturn = new ArrayList<>();
        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<List<MedicationDosageResponse>> empty =
                controller.getMissedDosages(patientId, null);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(HttpStatus.OK, empty.getStatusCode());
        assertNotNull(empty.getBody());
        assertTrue(empty.getBody().isEmpty());
        assertEquals(1, recorder.calls.size());
        assertEquals(patientId, recorder.calls.get(0)[0]);
        LocalDateTime used = (LocalDateTime) recorder.calls.get(0)[1];
        assertNotNull(used);
        assertFalse(used.isBefore(before));
        assertFalse(used.isAfter(after));
    }
}
