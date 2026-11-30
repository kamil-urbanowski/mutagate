package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.PatientDtos.PatientRequest;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.service.PatientService;
import java.lang.reflect.Method;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ResponseStatus;

class PatientControllerMutaGate2Test {

    static class RecordingPatientService extends PatientService {
        PatientRequest received;
        int calls;
        final PatientResponse toReturn;

        RecordingPatientService(PatientResponse toReturn) {
            super(null, null);
            this.toReturn = toReturn;
        }

        @Override
        public PatientResponse create(PatientRequest request) {
            calls++;
            received = request;
            return toReturn;
        }
    }

    @Test
    void createDelegatesToServiceAndDeclaresCreatedStatusAndAdminOnlyAccess() throws Exception {
        PatientRequest request =
                new PatientRequest(
                        "Jane Doe", "jane@example.com", "555-1234", LocalDate.of(1990, 5, 17), "F");
        PatientResponse expected =
                new PatientResponse(
                        42L, "Jane Doe", "jane@example.com", "555-1234", LocalDate.of(1990, 5, 17), "F");
        RecordingPatientService service = new RecordingPatientService(expected);
        PatientController controller = new PatientController(service, null);

        PatientResponse actual = controller.create(request);

        assertEquals(1, service.calls);
        assertSame(request, service.received);
        assertSame(expected, actual);

        Method method = PatientController.class.getMethod("create", PatientRequest.class);

        ResponseStatus status = method.getAnnotation(ResponseStatus.class);
        assertNotNull(status);
        assertEquals(HttpStatus.CREATED, status.value());

        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuthorize);
        assertEquals("hasRole('ADMIN')", preAuthorize.value());
    }
}
