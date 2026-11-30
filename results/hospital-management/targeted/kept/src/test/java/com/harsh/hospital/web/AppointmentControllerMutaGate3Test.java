package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import org.junit.jupiter.api.Test;

class AppointmentControllerMutaGate3Test {

    static class StubAppointmentService extends AppointmentService {
        Long receivedId;
        AppUserDetails receivedCaller;
        final AppointmentResponse toReturn;

        StubAppointmentService(AppointmentResponse toReturn) {
            super(null, null, null, null);
            this.toReturn = toReturn;
        }

        @Override
        public AppointmentResponse get(Long id, AppUserDetails caller) {
            this.receivedId = id;
            this.receivedCaller = caller;
            return toReturn;
        }
    }

    @Test
    void getReturnsServiceResponseAndPassesArguments() {
        AppointmentResponse expected = new AppointmentResponse(
                42L, 1L, "Pat", 2L, "Doc", null, null, "checkup", null, null, null);
        StubAppointmentService service = new StubAppointmentService(expected);
        AppointmentController controller = new AppointmentController(service);

        AppointmentResponse actual = controller.get(42L, null);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(42L, service.receivedId);
        assertEquals(null, service.receivedCaller);
    }
}
