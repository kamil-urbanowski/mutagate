package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.PatientDtos.PatientRequest;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.service.PatientService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PatientControllerMutaGate1Test {

    static class StubPatientService extends PatientService {
        PatientRequest received;
        final PatientResponse toReturn;

        StubPatientService(PatientResponse toReturn) {
            super(null, null);
            this.toReturn = toReturn;
        }

        @Override
        public PatientResponse create(PatientRequest request) {
            this.received = request;
            return toReturn;
        }
    }

    @Test
    void createReturnsServiceResultAndPassesRequest() {
        PatientResponse expected =
                new PatientResponse(
                        1L, "Jane Doe", "jane@example.com", "123", LocalDate.of(1990, 1, 1), "F");
        StubPatientService service = new StubPatientService(expected);
        PatientController controller = new PatientController(service, null);
        PatientRequest request =
                new PatientRequest("Jane Doe", "jane@example.com", "123", LocalDate.of(1990, 1, 1), "F");

        PatientResponse actual = controller.create(request);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertSame(request, service.received);
    }
}
