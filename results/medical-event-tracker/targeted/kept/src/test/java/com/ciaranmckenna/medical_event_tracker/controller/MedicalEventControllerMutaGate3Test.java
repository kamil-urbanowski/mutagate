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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicalEventControllerMutaGate3Test {

    @Test
    void getMedicalEventsBySeverityReturnsOkWithMappedResponses() {
        UUID patientId = UUID.randomUUID();
        MedicalEventSeverity severity = MedicalEventSeverity.SEVERE;

        MedicalEvent first = new MedicalEvent();
        first.setId(UUID.randomUUID());
        first.setPatientId(patientId);
        first.setTitle("First");
        first.setSeverity(severity);
        first.setCategory(MedicalEventCategory.SYMPTOM);

        MedicalEvent second = new MedicalEvent();
        second.setId(UUID.randomUUID());
        second.setPatientId(patientId);
        second.setTitle("Second");
        second.setSeverity(severity);
        second.setCategory(MedicalEventCategory.EMERGENCY);

        List<Object[]> serviceCalls = new ArrayList<>();

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {MedicalEventService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMedicalEventsByPatientIdAndSeverity")) {
                        serviceCalls.add(args);
                        return List.of(first, second);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse") && args[0] instanceof MedicalEvent e) {
                        return new MedicalEventResponse(e.getId(), e.getPatientId(), null, null,
                                e.getTitle(), null, e.getSeverity(), e.getCategory(),
                                null, null, null, null, null);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> result =
                controller.getMedicalEventsBySeverity(patientId, severity);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        List<MedicalEventResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());
        assertEquals(first.getId(), body.get(0).id());
        assertEquals("First", body.get(0).title());
        assertEquals(second.getId(), body.get(1).id());
        assertEquals("Second", body.get(1).title());

        assertEquals(1, serviceCalls.size());
        assertEquals(patientId, serviceCalls.get(0)[0]);
        assertEquals(severity, serviceCalls.get(0)[1]);
    }
}
