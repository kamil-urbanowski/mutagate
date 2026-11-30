package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.objenesis.ObjenesisStd;

class AppointmentControllerMutaGate4Test {

    static class StubService extends AppointmentService {
        Page<AppointmentResponse> result;
        Pageable seenPageable;

        StubService() {
            super(null, null, null, null);
        }

        @Override
        public Page<AppointmentResponse> list(AppUserDetails caller, Pageable pageable) {
            this.seenPageable = pageable;
            return result;
        }
    }

    @Test
    void listReturnsPageFromService() {
        StubService service = new ObjenesisStd().newInstance(StubService.class);
        AppointmentResponse response =
                new AppointmentResponse(
                        1L, 2L, "Pat", 3L, "Doc", null, null, "reason", null, null, null);
        Pageable pageable = PageRequest.of(0, 5);
        service.result = new PageImpl<>(List.of(response), pageable, 1);

        AppointmentController controller = new AppointmentController(service);

        Page<AppointmentResponse> actual = controller.list(null, pageable);

        assertSame(service.result, actual);
        assertSame(pageable, service.seenPageable);
    }
}
