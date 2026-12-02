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
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageControllerMutaGate8Test {

    @Test
    void getMedicationDosagesByPatientAndMedicationReturnsOkWithMappedBody() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        UUID dosageId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(dosageId);
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(time);
        dosage.setDosageAmount(new BigDecimal("2.5"));
        dosage.setDosageUnit("mg");
        dosage.setSchedule(DosageSchedule.AM);
        dosage.setAdministered(true);
        dosage.setNotes("note");

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicationDosagesByPatientIdAndMedicationId")
                            && patientId.equals(args[0]) && medicationId.equals(args[1])) {
                        return List.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<List<MedicationDosageResponse>> response =
                controller.getMedicationDosagesByPatientAndMedication(patientId, medicationId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<MedicationDosageResponse> body = response.getBody();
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
