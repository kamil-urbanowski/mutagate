package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.dto.AppointmentDtos.CancelRequest;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AppointmentControllerMutaGate2Test {

    static class RecordingService extends AppointmentService {
        final List<Long> ids = new ArrayList<>();
        final List<CancelRequest> requests = new ArrayList<>();
        final List<AppUserDetails> callers = new ArrayList<>();
        final List<AppointmentResponse> responses = new ArrayList<>();

        RecordingService() {
            super(null, null, null, null);
        }

        @Override
        public AppointmentResponse cancel(Long id, CancelRequest request, AppUserDetails caller) {
            ids.add(id);
            requests.add(request);
            callers.add(caller);
            AppointmentResponse response = new AppointmentResponse(
                    id, null, null, null, null, null, null, null, null, null,
                    request == null ? null : request.reason());
            responses.add(response);
            return response;
        }
    }

    @Test
    void cancelDelegatesArgumentsAndReturnsServiceResponse() {
        RecordingService service = new RecordingService();
        AppointmentController controller = new AppointmentController(service);

        CancelRequest request = new CancelRequest("patient is away");
        AppointmentResponse first = controller.cancel(42L, request, null);

        assertEquals(1, service.ids.size());
        assertEquals(42L, service.ids.get(0));
        assertSame(request, service.requests.get(0));
        assertNull(service.callers.get(0));
        assertSame(service.responses.get(0), first);
        assertEquals(42L, first.id());
        assertEquals("patient is away", first.cancelReason());

        AppointmentResponse second = controller.cancel(7L, null, null);

        assertEquals(2, service.ids.size());
        assertEquals(7L, service.ids.get(1));
        assertNull(service.requests.get(1));
        assertSame(service.responses.get(1), second);
        assertEquals(7L, second.id());
        assertNull(second.cancelReason());
    }
}
