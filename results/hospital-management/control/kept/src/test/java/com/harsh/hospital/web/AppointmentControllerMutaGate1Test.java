package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentRequest;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.dto.AppointmentDtos.CancelRequest;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ResponseStatus;

class AppointmentControllerMutaGate1Test {

    static class CapturingService extends AppointmentService {
        AppointmentRequest seenRequest;
        AppUserDetails seenCaller;
        int bookCalls;
        final AppointmentResponse toReturn;

        CapturingService(AppointmentResponse toReturn) {
            super(null, null, null, null);
            this.toReturn = toReturn;
        }

        @Override
        public AppointmentResponse book(AppointmentRequest request, AppUserDetails caller) {
            bookCalls++;
            seenRequest = request;
            seenCaller = caller;
            return toReturn;
        }

        @Override
        public AppointmentResponse cancel(Long id, CancelRequest request, AppUserDetails caller) {
            throw new AssertionError("cancel must not be called");
        }

        @Override
        public AppointmentResponse get(Long id, AppUserDetails caller) {
            throw new AssertionError("get must not be called");
        }

        @Override
        public Page<AppointmentResponse> list(AppUserDetails caller, Pageable pageable) {
            throw new AssertionError("list must not be called");
        }
    }

    @Test
    void bookDelegatesToServiceAndDeclaresCreatedStatusAndRoleRestriction() throws Exception {
        AppointmentResponse expected = new AppointmentResponse(
                10L, 1L, "Pat", 2L, "Doc",
                LocalDateTime.of(2030, 1, 1, 9, 0),
                null, "checkup", Instant.EPOCH, null, null);
        CapturingService service = new CapturingService(expected);
        AppointmentController controller = new AppointmentController(service);

        AppointmentRequest request = new AppointmentRequest(
                1L, 2L, LocalDateTime.of(2030, 1, 1, 9, 0), "checkup");

        AppointmentResponse actual = controller.book(request, null);

        assertSame(expected, actual);
        assertEquals(1, service.bookCalls);
        assertSame(request, service.seenRequest);
        assertNull(service.seenCaller);

        Method method = AppointmentController.class.getMethod(
                "book", AppointmentRequest.class, AppUserDetails.class);

        ResponseStatus status = method.getAnnotation(ResponseStatus.class);
        assertNotNull(status);
        assertEquals(HttpStatus.CREATED, status.value());

        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuthorize);
        assertEquals("hasAnyRole('PATIENT', 'ADMIN')", preAuthorize.value());
    }
}
