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

class MedicalEventControllerMutaGate5Test {

    @Test
    void getMedicalEventsBySeverityDelegatesWithArgumentsAndMapsInOrder() {
        UUID patientId = UUID.randomUUID();
        MedicalEventSeverity severity = MedicalEventSeverity.SEVERE;
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4);

        MedicalEvent first = new MedicalEvent(patientId, time, "First", "d1", severity,
                MedicalEventCategory.SYMPTOM, new BigDecimal("70.0"), new BigDecimal("170.0"), BigDecimal.ZERO);
        first.setId(UUID.randomUUID());
        MedicalEvent second = new MedicalEvent(patientId, time, "Second", "d2", severity,
                MedicalEventCategory.EMERGENCY, new BigDecimal("71.0"), new BigDecimal("171.0"), BigDecimal.ONE);
        second.setId(UUID.randomUUID());

        List<Object[]> serviceCalls = new ArrayList<>();
        List<String> serviceMethodNames = new ArrayList<>();

        MedicalEventService service = (MedicalEventService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventService.class},
                (proxy, method, args) -> {
                    serviceMethodNames.add(method.getName());
                    if (method.getName().equals("getMedicalEventsByPatientIdAndSeverity")) {
                        serviceCalls.add(args);
                        return List.of(first, second);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MapperService mapper = (MapperService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MapperService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("mapToResponse") && args[0] instanceof MedicalEvent e) {
                        return new MedicalEventResponse(e.getId(), e.getPatientId(), e.getMedicationId(),
                                e.getEventTime(), e.getTitle(), e.getDescription(), e.getSeverity(),
                                e.getCategory(), e.getWeightKg(), e.getHeightCm(), e.getDosageGiven(),
                                e.getCreatedAt(), e.getUpdatedAt());
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventController controller = new MedicalEventController(service, mapper);

        ResponseEntity<List<MedicalEventResponse>> result =
                controller.getMedicalEventsBySeverity(patientId, severity);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(1, serviceCalls.size());
        assertEquals(List.of("getMedicalEventsByPatientIdAndSeverity"), serviceMethodNames);
        assertEquals(patientId, serviceCalls.get(0)[0]);
        assertEquals(severity, serviceCalls.get(0)[1]);

        List<MedicalEventResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());
        assertEquals(first.getId(), body.get(0).id());
        assertEquals("First", body.get(0).title());
        assertEquals(MedicalEventCategory.SYMPTOM, body.get(0).category());
        assertEquals(second.getId(), body.get(1).id());
        assertEquals("Second", body.get(1).title());
        assertEquals(MedicalEventCategory.EMERGENCY, body.get(1).category());
        assertEquals(severity, body.get(1).severity());
    }
}
