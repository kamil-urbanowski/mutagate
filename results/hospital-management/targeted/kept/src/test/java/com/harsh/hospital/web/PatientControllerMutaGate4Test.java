package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.MedicalRecordService;
import com.harsh.hospital.service.PatientService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class PatientControllerMutaGate4Test {

    static class StubMedicalRecordService extends MedicalRecordService {
        Long seenId;
        AppUserDetails seenCaller;
        Pageable seenPageable;
        final Page<MedicalRecordResponse> toReturn;

        StubMedicalRecordService(Page<MedicalRecordResponse> toReturn) {
            super(null, null, null, null);
            this.toReturn = toReturn;
        }

        @Override
        public Page<MedicalRecordResponse> listForPatient(
                Long patientId, AppUserDetails caller, Pageable pageable) {
            this.seenId = patientId;
            this.seenCaller = caller;
            this.seenPageable = pageable;
            return toReturn;
        }
    }

    @Test
    void medicalRecordsReturnsPageFromServiceAndPassesArguments() {
        MedicalRecordResponse record =
                new MedicalRecordResponse(
                        1L, 7L, "Pat", 3L, "Doc", "Flu", "Rest", "None", null);
        Page<MedicalRecordResponse> page = new PageImpl<>(List.of(record));
        StubMedicalRecordService recordService = new StubMedicalRecordService(page);
        PatientController controller =
                new PatientController(new PatientService(null, null), recordService);
        Pageable pageable = PageRequest.of(2, 5);

        Page<MedicalRecordResponse> result = controller.medicalRecords(7L, null, pageable);

        assertNotNull(result);
        assertSame(page, result);
        assertEquals(7L, recordService.seenId);
        assertSame(pageable, recordService.seenPageable);
    }
}
