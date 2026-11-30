package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordRequest;
import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.MedicalRecordService;
import java.lang.reflect.Method;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ResponseStatus;

class MedicalRecordControllerMutaGate1Test {

    static class StubService extends MedicalRecordService {
        MedicalRecordRequest seenRequest;
        AppUserDetails seenCaller;
        int calls;
        MedicalRecordResponse toReturn;

        StubService() {
            super(null, null, null, null);
        }

        @Override
        public MedicalRecordResponse create(MedicalRecordRequest request, AppUserDetails caller) {
            calls++;
            seenRequest = request;
            seenCaller = caller;
            return toReturn;
        }
    }

    @Test
    void createDelegatesToServiceAndDeclaresCreatedStatusAndDoctorRole() throws Exception {
        StubService service = new ObjenesisStd().newInstance(StubService.class);
        service.toReturn = new MedicalRecordResponse(
                7L, 1L, "Pat", 2L, "Doc", "flu", "rest", "notes", Instant.parse("2024-01-01T00:00:00Z"));

        MedicalRecordController controller = new MedicalRecordController(service);
        MedicalRecordRequest request = new MedicalRecordRequest(1L, "flu", "rest", "notes");

        MedicalRecordResponse result = controller.create(request, null);

        assertSame(service.toReturn, result);
        assertEquals(1, service.calls);
        assertSame(request, service.seenRequest);
        assertNull(service.seenCaller);

        Method method = MedicalRecordController.class.getMethod(
                "create", MedicalRecordRequest.class, AppUserDetails.class);
        ResponseStatus status = method.getAnnotation(ResponseStatus.class);
        assertNotNull(status);
        assertEquals(HttpStatus.CREATED, status.value());
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuthorize);
        assertEquals("hasRole('DOCTOR')", preAuthorize.value());
    }
}
