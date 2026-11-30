package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.service.DoctorService;
import jakarta.validation.Valid;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

class DoctorControllerMutaGate1Test {

    static class StubDoctorService extends DoctorService {
        DoctorRequest received;
        int calls;
        DoctorResponse toReturn;

        StubDoctorService() {
            super(null, null);
        }

        @Override
        public DoctorResponse create(DoctorRequest request) {
            calls++;
            received = request;
            return toReturn;
        }
    }

    @Test
    void createDelegatesToServiceAndDeclaresCreatedStatusAndAdminSecurity() throws Exception {
        StubDoctorService stub = new ObjenesisStd().newInstance(StubDoctorService.class);
        DoctorResponse expected = new DoctorResponse(7L, "Jane Doe", "Cardiology", "jane@x.com", "123");
        stub.toReturn = expected;

        DoctorController controller = new DoctorController(stub);
        DoctorRequest request = new DoctorRequest("Jane Doe", "Cardiology", "jane@x.com", "123");

        DoctorResponse actual = controller.create(request);

        assertSame(expected, actual);
        assertEquals(1, stub.calls);
        assertSame(request, stub.received);

        Method method = DoctorController.class.getMethod("create", DoctorRequest.class);

        ResponseStatus status = method.getAnnotation(ResponseStatus.class);
        assertNotNull(status);
        assertEquals(HttpStatus.CREATED, status.value());

        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuthorize);
        assertEquals("hasRole('ADMIN')", preAuthorize.value());

        assertNotNull(method.getAnnotation(PostMapping.class));

        boolean hasValid = false;
        boolean hasBody = false;
        for (Annotation a : method.getParameterAnnotations()[0]) {
            if (a instanceof Valid) {
                hasValid = true;
            }
            if (a instanceof RequestBody) {
                hasBody = true;
            }
        }
        assertTrue(hasValid);
        assertTrue(hasBody);
    }
}
