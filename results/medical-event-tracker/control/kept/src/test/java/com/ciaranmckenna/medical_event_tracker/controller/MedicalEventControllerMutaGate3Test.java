package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventResponse;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.service.MapperService;
import com.ciaranmckenna.medical_event_tracker.service.MedicalEventService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicalEventControllerMutaGate3Test {

    private static MedicalEvent event(UUID id, UUID patientId, String title,
                                      MedicalEventSeverity severity, MedicalEventCategory category) {
        MedicalEvent e = new MedicalEvent();
        e.setId(id);
        e.setPatientId(patientId);
        e.setTitle(title);
        e.setSeverity(severity);
        e.setCategory(category);
        e.setEventTime(LocalDateTime.of(2024, 3, 5, 10, 30));
        e.setWeightKg(new BigDecimal("70.5"));
        e.setDosageGiven(BigDecimal.ZERO);
        return e;
    }

    @Test
    void getMedicalEventsByDateRange_passesArgumentsToServiceAndMapsEventsInOrder() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 3, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 3, 31, 23, 59);

        MedicalEvent first = event(UUID.randomUUID(), patientId, "First",
                MedicalEventSeverity.MILD, MedicalEventCategory.SYMPTOM);
        MedicalEvent second = event(UUID.randomUUID(), patientId, "Second",
                MedicalEventSeverity.SEVERE, MedicalEventCategory.EMERGENCY);

        List<Object[]> serviceCalls = new ArrayList<>();
        List<String> serviceMethods = new ArrayList<>();
        List<MedicalEvent> mapped = new ArrayList<>();

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventService.class},
                (proxy, method, args) -> {
                    serviceMethods.add(method.getName());
                    serviceCalls.add(args);
                    if (method.getName().equals("getMedicalEventsByPatientIdAndDateRange")) {
                        return List.of(first, second);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse") && args[0] instanceof MedicalEvent me) {
                        mapped.add(me);
                        return new MedicalEventResponse(me.getId(), me.getPatientId(), me.getMedicationId(),
                                me.getEventTime(), me.getTitle(), me.getDescription(), me.getSeverity(),
                                me.getCategory(), me.getWeightKg(), me.getHeightCm(), me.getDosageGiven(),
                                me.getCreatedAt(), me.getUpdatedAt());
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> response =
                controller.getMedicalEventsByDateRange(patientId, start, end);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, serviceCalls.size());
        assertEquals("getMedicalEventsByPatientIdAndDateRange", serviceMethods.get(0));
        assertEquals(patientId, serviceCalls.get(0)[0]);
        assertEquals(start, serviceCalls.get(0)[1]);
        assertEquals(end, serviceCalls.get(0)[2]);

        List<MedicalEventResponse> body = response.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());
        assertEquals(List.of(first, second), mapped);

        assertEquals(first.getId(), body.get(0).id());
        assertEquals("First", body.get(0).title());
        assertEquals(MedicalEventSeverity.MILD, body.get(0).severity());
        assertEquals(MedicalEventCategory.SYMPTOM, body.get(0).category());
        assertEquals(second.getId(), body.get(1).id());
        assertEquals("Second", body.get(1).title());
        assertEquals(MedicalEventSeverity.SEVERE, body.get(1).severity());
        assertEquals(MedicalEventCategory.EMERGENCY, body.get(1).category());
        assertEquals(patientId, body.get(1).patientId());
    }
}
