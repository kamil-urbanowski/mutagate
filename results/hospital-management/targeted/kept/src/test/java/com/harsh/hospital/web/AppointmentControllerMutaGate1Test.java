package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentRequest;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AppointmentControllerMutaGate1Test {

    private static class StubService extends AppointmentService {
        private final AppointmentResponse toReturn;

        StubService(AppointmentResponse toReturn) {
            super(null, null, null, null);
            this.toReturn = toReturn;
        }

        @Override
        public AppointmentResponse book(AppointmentRequest request, AppUserDetails caller) {
            return toReturn;
        }
    }

    @Test
    void bookReturnsResponseFromService() {
        AppointmentResponse expected = new AppointmentResponse(
                1L, 2L, "Patient", 3L, "Doctor",
                LocalDateTime.now().plusDays(1), null, "reason", null, null, null);
        AppointmentController controller = new AppointmentController(new StubService(expected));
        AppointmentRequest request =
                new AppointmentRequest(2L, 3L, LocalDateTime.now().plusDays(1), "reason");

        AppointmentResponse actual = controller.book(request, null);

        assertNotNull(actual);
        assertSame(expected, actual);
    }
}
