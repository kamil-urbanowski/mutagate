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

class MedicalEventControllerMutaGate4Test {

    @Test
    void getRecentMedicalEventsReturnsOkWithMappedResponses() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        MedicalEvent event = new MedicalEvent(patientId, now, "Headache", "desc",
                MedicalEventSeverity.MILD, MedicalEventCategory.SYMPTOM,
                new BigDecimal("70.0"), new BigDecimal("170.0"), BigDecimal.ZERO);

        MedicalEventResponse expected = new MedicalEventResponse(UUID.randomUUID(), patientId, null,
                now, "Headache", "desc", MedicalEventSeverity.MILD, MedicalEventCategory.SYMPTOM,
                new BigDecimal("70.0"), new BigDecimal("170.0"), BigDecimal.ZERO, now, now);

        List<Object> capturedArgs = new ArrayList<>();

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{MedicalEventService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getRecentMedicalEventsByPatientId")) {
                        capturedArgs.add(args[0]);
                        capturedArgs.add(args[1]);
                        return List.of(event);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse") && args[0] == event) {
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> result = controller.getRecentMedicalEvents(patientId, 5);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(List.of(expected), result.getBody());
        assertEquals(patientId, capturedArgs.get(0));
        assertEquals(5, capturedArgs.get(1));
    }
}
