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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicalEventControllerMutaGate2Test {

    @Test
    void getMedicalEventsByDateRangeReturnsOkWithMappedResponses() {
        UUID patientId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 23, 59);

        MedicalEvent event = new MedicalEvent();
        event.setId(eventId);
        event.setPatientId(patientId);

        MedicalEventResponse expected = new MedicalEventResponse(
                eventId, patientId, null, start, "Title", "Desc",
                MedicalEventSeverity.MILD, MedicalEventCategory.SYMPTOM,
                new BigDecimal("70.0"), null, BigDecimal.ZERO, null, null);

        List<Object[]> capturedArgs = new ArrayList<>();

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicalEventsByPatientIdAndDateRange")) {
                        capturedArgs.add(args);
                        return List.of(event);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse")
                            && args != null && args.length == 1 && args[0] == event) {
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> response =
                controller.getMedicalEventsByDateRange(patientId, start, end);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(expected), response.getBody());
        assertEquals(1, capturedArgs.size());
        assertEquals(patientId, capturedArgs.get(0)[0]);
        assertEquals(start, capturedArgs.get(0)[1]);
        assertEquals(end, capturedArgs.get(0)[2]);
    }
}
