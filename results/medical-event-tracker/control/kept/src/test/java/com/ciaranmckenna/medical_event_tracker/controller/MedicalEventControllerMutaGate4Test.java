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

class MedicalEventControllerMutaGate4Test {

    @Test
    void getMedicalEventsByCategoryDelegatesAndMapsEachEventInOrder() {
        UUID patientId = UUID.randomUUID();
        MedicalEventCategory category = MedicalEventCategory.EMERGENCY;

        MedicalEvent first = new MedicalEvent();
        first.setId(UUID.randomUUID());
        first.setTitle("first");
        first.setSeverity(MedicalEventSeverity.SEVERE);
        first.setCategory(category);

        MedicalEvent second = new MedicalEvent();
        second.setId(UUID.randomUUID());
        second.setTitle("second");
        second.setSeverity(MedicalEventSeverity.MILD);
        second.setCategory(category);

        List<Object[]> serviceCalls = new ArrayList<>();
        List<String> serviceMethods = new ArrayList<>();
        List<MedicalEvent> mapped = new ArrayList<>();

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventService.class},
                (proxy, method, args) -> {
                    serviceMethods.add(method.getName());
                    if (method.getName().equals("getMedicalEventsByPatientIdAndCategory")) {
                        serviceCalls.add(args);
                        return List.of(first, second);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse")
                            && args != null && args.length == 1
                            && args[0] instanceof MedicalEvent) {
                        MedicalEvent e = (MedicalEvent) args[0];
                        mapped.add(e);
                        return new MedicalEventResponse(
                                e.getId(), e.getPatientId(), null, null,
                                e.getTitle(), null, e.getSeverity(), e.getCategory(),
                                null, null, null, null, null);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> result =
                controller.getMedicalEventsByCategory(patientId, category);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        List<MedicalEventResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());
        assertEquals(first.getId(), body.get(0).id());
        assertEquals("first", body.get(0).title());
        assertEquals(MedicalEventSeverity.SEVERE, body.get(0).severity());
        assertEquals(second.getId(), body.get(1).id());
        assertEquals("second", body.get(1).title());
        assertEquals(category, body.get(1).category());

        assertEquals(1, serviceCalls.size());
        assertEquals(patientId, serviceCalls.get(0)[0]);
        assertEquals(category, serviceCalls.get(0)[1]);
        assertEquals(List.of("getMedicalEventsByPatientIdAndCategory"), serviceMethods);

        assertEquals(2, mapped.size());
        assertEquals(first, mapped.get(0));
        assertEquals(second, mapped.get(1));
    }
}
