package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.AppointmentService;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

class AppointmentControllerMutaGate3Test {

    static class RecordingService extends AppointmentService {
        AppUserDetails seenCaller;
        Pageable seenPageable;
        int calls;
        Page<AppointmentResponse> result;

        RecordingService() {
            super(null, null, null, null);
        }

        @Override
        public Page<AppointmentResponse> list(AppUserDetails caller, Pageable pageable) {
            calls++;
            seenCaller = caller;
            seenPageable = pageable;
            return result;
        }
    }

    @Test
    void listDelegatesToServiceAndDeclaresPageableDefaults() throws Exception {
        RecordingService service = new RecordingService();
        Page<AppointmentResponse> expected = new PageImpl<>(List.of(), PageRequest.of(2, 5), 0);
        service.result = expected;
        AppointmentController controller = new AppointmentController(service);
        Pageable pageable = PageRequest.of(2, 5);

        Page<AppointmentResponse> actual = controller.list(null, pageable);

        assertSame(expected, actual);
        assertEquals(1, service.calls);
        assertSame(pageable, service.seenPageable);
        assertEquals(null, service.seenCaller);

        Method method = AppointmentController.class.getMethod("list", AppUserDetails.class, Pageable.class);
        PageableDefault def = null;
        for (java.lang.annotation.Annotation a : method.getParameterAnnotations()[1]) {
            if (a instanceof PageableDefault) {
                def = (PageableDefault) a;
            }
        }
        assertNotNull(def);
        assertEquals(20, def.size());
        assertArrayEquals(new String[] {"startTime"}, def.sort());
    }
}
