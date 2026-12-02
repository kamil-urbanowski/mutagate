package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientControllerMutaGate1Test {

    private static class Recorder {
        final List<Object[]> calls = new ArrayList<>();
        boolean result = true;
        boolean fail = false;
    }

    @Test
    void checkPatientExistsHandlesValidInvalidAndFailingServiceCalls() {
        Recorder recorder = new Recorder();
        PatientService service = (PatientService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("patientExists")) {
                        recorder.calls.add(args);
                        if (recorder.fail) {
                            throw new RuntimeException("boom");
                        }
                        return recorder.result;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        PatientController controller = new PatientController(service);
        User user = new User();

        // Valid date, service returns true
        ResponseEntity<Boolean> response = controller.checkPatientExists("John", "Doe", "1990-05-17", user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.TRUE, response.getBody());
        assertEquals(1, recorder.calls.size());
        Object[] args = recorder.calls.get(0);
        assertEquals("John", args[0]);
        assertEquals("Doe", args[1]);
        assertEquals(LocalDate.of(1990, 5, 17), args[2]);
        assertSame(user, args[3]);

        // Valid date, service returns false
        recorder.result = false;
        response = controller.checkPatientExists("Jane", "Roe", "2000-01-02", user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody());
        assertEquals(2, recorder.calls.size());

        // Unparseable date: bad request and service never invoked
        response = controller.checkPatientExists("John", "Doe", "17/05/1990", user);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        assertEquals(2, recorder.calls.size());

        // Service throws: bad request
        recorder.fail = true;
        response = controller.checkPatientExists("John", "Doe", "1990-05-17", user);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(3, recorder.calls.size());
    }
}
