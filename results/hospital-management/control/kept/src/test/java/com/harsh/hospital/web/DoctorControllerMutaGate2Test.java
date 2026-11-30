package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.service.DoctorService;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

class DoctorControllerMutaGate2Test {

    private static class RecordingDoctorService extends DoctorService {
        Pageable received;
        int calls;
        final Page<DoctorResponse> toReturn;

        RecordingDoctorService(Page<DoctorResponse> toReturn) {
            super(null, null);
            this.toReturn = toReturn;
        }

        @Override
        public Page<DoctorResponse> list(Pageable pageable) {
            calls++;
            received = pageable;
            return toReturn;
        }
    }

    @Test
    void listDelegatesToServiceWithSamePageableAndDeclaresDefaults() throws Exception {
        DoctorResponse doctor = new DoctorResponse(1L, "Dr. Who", "Cardiology", "who@example.com", "123");
        Pageable pageable = PageRequest.of(2, 5);
        Page<DoctorResponse> page = new PageImpl<>(List.of(doctor), pageable, 11);
        RecordingDoctorService service = new RecordingDoctorService(page);
        DoctorController controller = new DoctorController(service);

        Page<DoctorResponse> result = controller.list(pageable);

        assertSame(page, result);
        assertSame(pageable, service.received);
        assertEquals(1, service.calls);

        Method method = DoctorController.class.getMethod("list", Pageable.class);
        PageableDefault defaults = method.getParameters()[0].getAnnotation(PageableDefault.class);
        assertNotNull(defaults);
        assertEquals(20, defaults.size());
        assertArrayEquals(new String[] {"fullName"}, defaults.sort());
    }
}
