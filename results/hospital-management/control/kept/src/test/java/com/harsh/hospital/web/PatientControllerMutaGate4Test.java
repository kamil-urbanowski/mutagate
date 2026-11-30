package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.service.MedicalRecordService;
import com.harsh.hospital.service.PatientService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class PatientControllerMutaGate4Test {

    static class StubPatientService extends PatientService {
        final PatientResponse response;
        Long seenId;

        StubPatientService(PatientResponse response) {
            super(null, null);
            this.response = response;
        }

        @Override
        public PatientResponse get(Long id, AppUserDetails caller) {
            this.seenId = id;
            return response;
        }
    }

    static class StubMedicalRecordService extends MedicalRecordService {
        final Page<MedicalRecordResponse> page;
        Long seenId;
        Pageable seenPageable;

        StubMedicalRecordService(Page<MedicalRecordResponse> page) {
            super(null, null, null, null);
            this.page = page;
        }

        @Override
        public Page<MedicalRecordResponse> listForPatient(
                Long patientId, AppUserDetails caller, Pageable pageable) {
            this.seenId = patientId;
            this.seenPageable = pageable;
            return page;
        }
    }

    @Test
    void constructorWiresEachServiceToItsOwnEndpoint() {
        PatientResponse patient = new PatientResponse(7L, "Jane Doe", null, null, null, null);
        MedicalRecordResponse record = new MedicalRecordResponse(
                1L, 7L, "Jane Doe", 2L, "Dr X", "Flu", "Rest", "None", Instant.EPOCH);
        Page<MedicalRecordResponse> page = new PageImpl<>(List.of(record));

        StubPatientService patientService = new StubPatientService(patient);
        StubMedicalRecordService recordService = new StubMedicalRecordService(page);

        PatientController controller = new PatientController(patientService, recordService);

        PatientResponse gotPatient = controller.get(7L, null);
        assertSame(patient, gotPatient);
        assertEquals(7L, patientService.seenId);

        Pageable pageable = PageRequest.of(1, 5);
        Page<MedicalRecordResponse> gotPage = controller.medicalRecords(9L, null, pageable);
        assertSame(page, gotPage);
        assertEquals(9L, recordService.seenId);
        assertSame(pageable, recordService.seenPageable);
    }
}
