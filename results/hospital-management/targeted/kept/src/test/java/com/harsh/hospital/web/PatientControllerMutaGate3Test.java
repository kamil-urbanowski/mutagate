package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.service.PatientService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class PatientControllerMutaGate3Test {

    static class StubPatientService extends PatientService {
        Pageable receivedPageable;
        final Page<PatientResponse> toReturn;

        StubPatientService(Page<PatientResponse> toReturn) {
            super(null, null);
            this.toReturn = toReturn;
        }

        @Override
        public Page<PatientResponse> list(Pageable pageable) {
            this.receivedPageable = pageable;
            return toReturn;
        }
    }

    @Test
    void listReturnsPageFromServiceUsingGivenPageable() {
        PatientResponse patient = new PatientResponse(1L, "Jane Doe", "jane@example.com", "555", null, "F");
        Page<PatientResponse> page = new PageImpl<>(List.of(patient));
        StubPatientService service = new StubPatientService(page);
        PatientController controller = new PatientController(service, null);
        Pageable pageable = PageRequest.of(2, 5);

        Page<PatientResponse> result = controller.list(pageable);

        assertNotNull(result);
        assertSame(page, result);
        assertSame(pageable, service.receivedPageable);
    }
}
