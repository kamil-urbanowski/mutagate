package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordRequest;
import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.MedicalRecordService;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class MedicalRecordControllerMutaGate1Test {

    private static class StubService extends MedicalRecordService {
        private final MedicalRecordResponse toReturn;
        MedicalRecordRequest seenRequest;
        AppUserDetails seenCaller;

        StubService(MedicalRecordResponse toReturn) {
            super(null, null, null, null);
            this.toReturn = toReturn;
        }

        @Override
        public MedicalRecordResponse create(MedicalRecordRequest request, AppUserDetails caller) {
            this.seenRequest = request;
            this.seenCaller = caller;
            return toReturn;
        }
    }

    @Test
    void createReturnsResponseFromServiceAndPassesArguments() {
        MedicalRecordResponse expected = new MedicalRecordResponse(
                1L, 2L, "Patient", 3L, "Doctor", "Flu", "Rest", "Notes", Instant.parse("2024-01-01T00:00:00Z"));
        StubService service = new StubService(expected);
        MedicalRecordController controller = new MedicalRecordController(service);
        MedicalRecordRequest request = new MedicalRecordRequest(2L, "Flu", "Rest", "Notes");

        MedicalRecordResponse actual = controller.create(request, null);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertSame(request, service.seenRequest);
        assertEquals(null, service.seenCaller);
    }
}
