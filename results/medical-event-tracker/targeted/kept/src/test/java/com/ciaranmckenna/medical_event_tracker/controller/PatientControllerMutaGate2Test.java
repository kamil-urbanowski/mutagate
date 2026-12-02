package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientControllerMutaGate2Test {

    @Test
    void getAllPatientsReturnsOkResponseWithServiceResult() {
        PatientResponse patient = new PatientResponse(
                UUID.randomUUID(),
                "Jane",
                "Doe",
                "Jane Doe",
                LocalDate.of(1990, 1, 1),
                35,
                null,
                new BigDecimal("70.0"),
                new BigDecimal("170.0"),
                new BigDecimal("24.2"),
                "notes",
                true,
                0,
                LocalDateTime.of(2020, 1, 1, 0, 0),
                LocalDateTime.of(2020, 1, 2, 0, 0));
        List<PatientResponse> expected = List.of(patient);
        User user = new User();

        PatientService service = (PatientService) Proxy.newProxyInstance(
                PatientService.class.getClassLoader(),
                new Class<?>[] {PatientService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getAllPatients") && args != null && args[0] == user) {
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientController controller = new PatientController(service);

        ResponseEntity<List<PatientResponse>> response = controller.getAllPatients(user);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
    }
}
