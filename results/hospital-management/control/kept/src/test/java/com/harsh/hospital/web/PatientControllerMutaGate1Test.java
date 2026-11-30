package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.MedicalRecordService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class PatientControllerMutaGate1Test {

    static class RecordingMedicalRecordService extends MedicalRecordService {
        Long seenPatientId;
        AppUserDetails seenCaller;
        Pageable seenPageable;
        int calls;
        Page<MedicalRecordResponse> toReturn;

        RecordingMedicalRecordService() {
            super(null, null, null, null);
        }

        @Override
        public Page<MedicalRecordResponse> listForPatient(
                Long patientId, AppUserDetails caller, Pageable pageable) {
            calls++;
            seenPatientId = patientId;
            seenCaller = caller;
            seenPageable = pageable;
            return toReturn;
        }
    }

    @Test
    void medicalRecordsDelegatesToMedicalRecordServiceAndReturnsItsPage() {
        RecordingMedicalRecordService service = new RecordingMedicalRecordService();
        MedicalRecordResponse record = new MedicalRecordResponse(
                10L, 42L, "Jane Doe", 7L, "Dr. Who", "Flu", "Rest", "None", Instant.EPOCH);
        Page<MedicalRecordResponse> page = new PageImpl<>(List.of(record));
        service.toReturn = page;

        PatientController controller = new PatientController(null, service);
        Pageable pageable = PageRequest.of(2, 5);

        Page<MedicalRecordResponse> result = controller.medicalRecords(42L, null, pageable);

        assertSame(page, result);
        assertEquals(1, service.calls);
        assertEquals(42L, service.seenPatientId);
        assertSame(pageable, service.seenPageable);
        assertEquals(null, service.seenCaller);
    }
}
