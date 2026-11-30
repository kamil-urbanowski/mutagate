package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.service.DoctorService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class DoctorControllerMutaGate3Test {

    static class StubDoctorService extends DoctorService {
        Pageable captured;
        final Page<DoctorResponse> result;

        StubDoctorService(Page<DoctorResponse> result) {
            super(null, null);
            this.result = result;
        }

        @Override
        public Page<DoctorResponse> list(Pageable pageable) {
            this.captured = pageable;
            return result;
        }
    }

    @Test
    void listReturnsPageFromServiceAndPassesPageable() {
        DoctorResponse doctor = new DoctorResponse(1L, "Dr. Who", "Cardiology", "who@example.com", "123");
        Page<DoctorResponse> page = new PageImpl<>(List.of(doctor));
        StubDoctorService service = new StubDoctorService(page);
        DoctorController controller = new DoctorController(service);
        Pageable pageable = PageRequest.of(2, 5);

        Page<DoctorResponse> actual = controller.list(pageable);

        assertNotNull(actual);
        assertSame(page, actual);
        assertSame(pageable, service.captured);
    }
}
