package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.PatientCreateRequest;
import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PatientControllerMutaGate1Test {

    @Test
    void invalidDateOfBirthReturnsBadRequestResponse() {
        InvocationHandler handler = (proxy, method, args) -> {
            throw new AssertionError("Service should not be called for invalid date");
        };
        PatientService service = (PatientService) Proxy.newProxyInstance(
                PatientService.class.getClassLoader(),
                new Class<?>[]{PatientService.class},
                handler);

        PatientController controller = new PatientController(service);

        ResponseEntity<Boolean> response =
                controller.checkPatientExists("John", "Doe", "not-a-date", new User());

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
