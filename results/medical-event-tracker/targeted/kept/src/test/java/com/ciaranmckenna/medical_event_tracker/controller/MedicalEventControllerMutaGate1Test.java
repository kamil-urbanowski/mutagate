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

class MedicalEventControllerMutaGate1Test {

    @Test
    void getMedicalEventsByCategoryReturnsOkWithMappedResponses() {
        UUID patientId = UUID.randomUUID();
        MedicalEventCategory category = MedicalEventCategory.SYMPTOM;

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setTitle("Headache");
        event.setCategory(category);

        MedicalEventResponse expected = new MedicalEventResponse(
                event.getId(), patientId, null, LocalDateTime.now(), "Headache", "desc",
                MedicalEventSeverity.MILD, category, new BigDecimal("70.0"), null,
                BigDecimal.ZERO, null, null);

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicalEventsByPatientIdAndCategory")
                            && patientId.equals(args[0]) && category == args[1]) {
                        return List.of(event);
                    }
                    return null;
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse")
                            && method.getParameterTypes()[0] == MedicalEvent.class
                            && args[0] == event) {
                        return expected;
                    }
                    return null;
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> result =
                controller.getMedicalEventsByCategory(patientId, category);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(List.of(expected), result.getBody());
    }
}
