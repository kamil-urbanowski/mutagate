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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationDosageControllerMutaGate5Test {

    @Test
    void getMedicationDosageByIdReturnsOkWhenPresentAndNotFoundWhenAbsent() {
        UUID existingId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(existingId);
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(time);
        dosage.setDosageAmount(new BigDecimal("2.5"));
        dosage.setDosageUnit("mg");
        dosage.setSchedule(DosageSchedule.AM);
        dosage.setAdministered(true);
        dosage.setNotes("note");

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicationDosageById")) {
                        UUID requested = (UUID) args[0];
                        return requested.equals(existingId) ? Optional.of(dosage) : Optional.empty();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<MedicationDosageResponse> found = controller.getMedicationDosageById(existingId);
        assertEquals(HttpStatus.OK, found.getStatusCode());
        MedicationDosageResponse body = found.getBody();
        assertNotNull(body);
        assertEquals(existingId, body.id());
        assertEquals(patientId, body.patientId());
        assertEquals(medicationId, body.medicationId());
        assertEquals(time, body.administrationTime());
        assertEquals(new BigDecimal("2.5"), body.dosageAmount());
        assertEquals("mg", body.dosageUnit());
        assertEquals(DosageSchedule.AM, body.schedule());
        assertEquals("note", body.notes());

        ResponseEntity<MedicationDosageResponse> notFound = controller.getMedicationDosageById(missingId);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertNull(notFound.getBody());
    }
}
