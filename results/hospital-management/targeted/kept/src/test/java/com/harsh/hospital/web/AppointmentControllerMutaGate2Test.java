package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.dto.AppointmentDtos.CancelRequest;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import org.junit.jupiter.api.Test;

class AppointmentControllerMutaGate2Test {

    static class StubAppointmentService extends AppointmentService {
        Long receivedId;
        CancelRequest receivedRequest;
        AppUserDetails receivedCaller;
        final AppointmentResponse toReturn;

        StubAppointmentService(AppointmentResponse toReturn) {
            super(null, null, null, null);
            this.toReturn = toReturn;
        }

        @Override
        public AppointmentResponse cancel(Long id, CancelRequest request, AppUserDetails caller) {
            this.receivedId = id;
            this.receivedRequest = request;
            this.receivedCaller = caller;
            return toReturn;
        }
    }

    @Test
    void cancelReturnsServiceResponseAndPassesArguments() {
        AppointmentResponse expected = new AppointmentResponse(
                42L, 1L, "Patient", 2L, "Doctor", null, null, "reason", null, null, "no longer needed");
        StubAppointmentService service = new StubAppointmentService(expected);
        AppointmentController controller = new AppointmentController(service);
        CancelRequest request = new CancelRequest("no longer needed");

        AppointmentResponse actual = controller.cancel(42L, request, null);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(42L, service.receivedId);
        assertSame(request, service.receivedRequest);
        assertEquals(null, service.receivedCaller);
    }
}
