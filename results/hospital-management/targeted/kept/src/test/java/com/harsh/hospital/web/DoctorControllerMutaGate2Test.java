package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.service.DoctorService;
import org.junit.jupiter.api.Test;

class DoctorControllerMutaGate2Test {

    private static class StubDoctorService extends DoctorService {
        private final DoctorResponse response;
        private Long requestedId;

        StubDoctorService(DoctorResponse response) {
            super(null, null);
            this.response = response;
        }

        @Override
        public DoctorResponse get(Long id) {
            this.requestedId = id;
            return response;
        }
    }

    @Test
    void getReturnsResponseFromServiceForGivenId() {
        DoctorResponse expected = new DoctorResponse(7L, "Dr. Who", "Cardiology", "who@example.com", "123");
        StubDoctorService service = new StubDoctorService(expected);
        DoctorController controller = new DoctorController(service);

        DoctorResponse actual = controller.get(7L);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(7L, service.requestedId);
    }
}
