package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AppointmentControllerMutaGate4Test {

    static class RecordingService extends AppointmentService {
        Long receivedId;
        AppUserDetails receivedCaller;
        int calls;
        AppointmentResponse toReturn;
        RuntimeException toThrow;

        RecordingService() {
            super(null, null, null, null);
        }

        @Override
        public AppointmentResponse get(Long id, AppUserDetails caller) {
            calls++;
            receivedId = id;
            receivedCaller = caller;
            if (toThrow != null) {
                throw toThrow;
            }
            return toReturn;
        }
    }

    @Test
    void getDelegatesToServiceAndReturnsItsResultOrPropagatesFailure() {
        RecordingService service = new RecordingService();
        AppointmentResponse response = new AppointmentResponse(
                42L, 1L, "Pat", 2L, "Doc",
                LocalDateTime.of(2030, 1, 1, 10, 0),
                null, "checkup", null, null, null);
        service.toReturn = response;
        AppointmentController controller = new AppointmentController(service);

        AppointmentResponse result = controller.get(42L, null);

        assertSame(response, result);
        assertEquals(42L, service.receivedId);
        assertNull(service.receivedCaller);
        assertEquals(1, service.calls);

        IllegalStateException failure = new IllegalStateException("not allowed");
        service.toThrow = failure;
        IllegalStateException thrown =
                assertThrows(IllegalStateException.class, () -> controller.get(7L, null));
        assertSame(failure, thrown);
        assertEquals(7L, service.receivedId);
        assertEquals(2, service.calls);
    }
}
