package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.service.DoctorService;
import org.junit.jupiter.api.Test;

class DoctorControllerMutaGate3Test {

    private static class StubDoctorService extends DoctorService {
        Long receivedId;
        int calls;
        final DoctorResponse response;

        StubDoctorService(DoctorResponse response) {
            super(null, null);
            this.response = response;
        }

        @Override
        public DoctorResponse get(Long id) {
            calls++;
            receivedId = id;
            return response;
        }
    }

    @Test
    void getDelegatesIdToServiceAndReturnsItsResponse() {
        DoctorResponse expected = new DoctorResponse(42L, "Dr. Jane Doe", "Cardiology", "jane@example.com", "555-1234");
        StubDoctorService service = new StubDoctorService(expected);
        DoctorController controller = new DoctorController(service);

        DoctorResponse actual = controller.get(42L);

        assertSame(expected, actual);
        assertEquals(1, service.calls);
        assertEquals(42L, service.receivedId);
    }
}
