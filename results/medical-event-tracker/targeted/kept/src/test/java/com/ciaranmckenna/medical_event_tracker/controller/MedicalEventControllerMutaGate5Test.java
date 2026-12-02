package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventResponse;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.service.MapperService;
import com.ciaranmckenna.medical_event_tracker.service.MedicalEventService;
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

class MedicalEventControllerMutaGate5Test {

    @Test
    void searchMedicalEventsReturnsOkResponseWithMappedBody() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4);

        MedicalEvent event = new MedicalEvent(patientId, time, "Fever", "High temp",
                MedicalEventSeverity.MILD, MedicalEventCategory.SYMPTOM,
                new BigDecimal("70.5"), new BigDecimal("175.0"), BigDecimal.ZERO);

        MedicalEventResponse expected = new MedicalEventResponse(
                UUID.randomUUID(), patientId, null, time, "Fever", "High temp",
                MedicalEventSeverity.MILD, MedicalEventCategory.SYMPTOM,
                new BigDecimal("70.5"), new BigDecimal("175.0"), BigDecimal.ZERO,
                time, time);

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                MedicalEventService.class.getClassLoader(),
                new Class<?>[] {MedicalEventService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("searchMedicalEventsByPatientId")
                            && patientId.equals(args[0]) && "fever".equals(args[1])) {
                        return List.of(event);
                    }
                    return null;
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                MapperService.class.getClassLoader(),
                new Class<?>[] {MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse") && args[0] == event) {
                        return expected;
                    }
                    return null;
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> response =
                controller.searchMedicalEvents(patientId, "fever");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(List.of(expected), response.getBody());
    }
}
