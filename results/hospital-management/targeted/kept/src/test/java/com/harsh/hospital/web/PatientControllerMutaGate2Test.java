package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.MedicalRecordService;
import com.harsh.hospital.service.PatientService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PatientControllerMutaGate2Test {

    static class StubPatientService extends PatientService {
        Long receivedId;
        AppUserDetails receivedCaller;
        final PatientResponse toReturn;

        StubPatientService(PatientResponse toReturn) {
            super(null, null);
            this.toReturn = toReturn;
        }

        @Override
        public PatientResponse get(Long id, AppUserDetails caller) {
            this.receivedId = id;
            this.receivedCaller = caller;
            return toReturn;
        }
    }

    static class StubMedicalRecordService extends MedicalRecordService {
        StubMedicalRecordService() {
            super(null, null, null, null);
        }
    }

    @Test
    void getReturnsServiceResultAndPassesArguments() {
        PatientResponse expected =
                new PatientResponse(
                        7L, "Jane Doe", "jane@example.com", "555-1234",
                        LocalDate.of(1990, 1, 1), "F");
        StubPatientService service = new StubPatientService(expected);
        PatientController controller =
                new PatientController(service, new StubMedicalRecordService());

        PatientResponse actual = controller.get(7L, null);

        assertSame(expected, actual);
        assertEquals(7L, service.receivedId);
        assertNull(service.receivedCaller);
    }
}
