package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.service.DoctorService;
import org.junit.jupiter.api.Test;

class DoctorControllerMutaGate1Test {

    static class StubDoctorService extends DoctorService {
        DoctorRequest receivedRequest;
        final DoctorResponse responseToReturn;

        StubDoctorService(DoctorResponse responseToReturn) {
            super(null, null);
            this.responseToReturn = responseToReturn;
        }

        @Override
        public DoctorResponse create(DoctorRequest request) {
            this.receivedRequest = request;
            return responseToReturn;
        }
    }

    @Test
    void createReturnsServiceResponse() {
        DoctorResponse expected =
                new DoctorResponse(1L, "Dr. Who", "Cardiology", "who@example.com", "123456");
        StubDoctorService service = new StubDoctorService(expected);
        DoctorController controller = new DoctorController(service);
        DoctorRequest request =
                new DoctorRequest("Dr. Who", "Cardiology", "who@example.com", "123456");

        DoctorResponse actual = controller.create(request);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertSame(request, service.receivedRequest);
    }
}
