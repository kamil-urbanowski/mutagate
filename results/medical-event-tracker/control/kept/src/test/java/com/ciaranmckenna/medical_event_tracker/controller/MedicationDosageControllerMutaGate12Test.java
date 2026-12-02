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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageControllerMutaGate12Test {

    @Test
    void constructorStoresServiceAndControllerDelegatesToIt() {
        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(id);
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(time);
        dosage.setDosageAmount(new BigDecimal("2.5"));
        dosage.setDosageUnit("mg");
        dosage.setSchedule(DosageSchedule.AM);
        dosage.setAdministered(true);
        dosage.setNotes("note");

        List<Object> receivedIds = new ArrayList<>();
        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                MedicationDosageService.class.getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicationDosageById")) {
                        receivedIds.add(args[0]);
                        return Optional.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);
        ResponseEntity<MedicationDosageResponse> response = controller.getMedicationDosageById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, receivedIds.size());
        assertEquals(id, receivedIds.get(0));
        MedicationDosageResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(id, body.id());
        assertEquals(patientId, body.patientId());
        assertEquals(medicationId, body.medicationId());
        assertEquals(time, body.administrationTime());
        assertEquals(new BigDecimal("2.5"), body.dosageAmount());
        assertEquals("mg", body.dosageUnit());
        assertEquals(DosageSchedule.AM, body.schedule());
        assertEquals(true, body.administered());
        assertEquals("note", body.notes());
    }
}
