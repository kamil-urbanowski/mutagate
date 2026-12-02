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

class MedicationDosageControllerMutaGate13Test {

    @Test
    void getRecentDosagesReturnsOkResponseWithMappedBody() {
        UUID patientId = UUID.randomUUID();
        UUID dosageId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4);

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
                    if (method.getName().equals("getRecentDosages")
                            && patientId.equals(args[0])
                            && Integer.valueOf(5).equals(args[1])) {
                        return List.of(dosage);
                    }
                    return List.of();
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<List<MedicationDosageResponse>> result = controller.getRecentDosages(patientId, 5);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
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
