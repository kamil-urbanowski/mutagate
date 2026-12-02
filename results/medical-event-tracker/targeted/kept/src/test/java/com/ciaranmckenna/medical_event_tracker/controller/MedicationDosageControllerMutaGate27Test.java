package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageControllerMutaGate27Test {

    @Test
    void updateMapsAdministrationTimeToEntityAndResponse() {
        AtomicReference<MedicationDosage> captured = new AtomicReference<>();

        MedicationDosageService service = (MedicationDosageService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {MedicationDosageService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("updateMedicationDosage")) {
                        MedicationDosage d = (MedicationDosage) args[0];
                        captured.set(d);
                        return d;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageController controller = new MedicationDosageController(service);

        UUID id = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 3, 15, 8, 30, 0);
        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id,
                UUID.randomUUID(),
                UUID.randomUUID(),
                time,
                new BigDecimal("2.5"),
                "mg",
                DosageSchedule.AM,
                true,
                "note");

        ResponseEntity<MedicationDosageResponse> result = controller.updateMedicationDosage(id, request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(captured.get());
        assertEquals(time, captured.get().getAdministrationTime());
        assertNotNull(result.getBody());
        assertEquals(time, result.getBody().administrationTime());
    }
}
