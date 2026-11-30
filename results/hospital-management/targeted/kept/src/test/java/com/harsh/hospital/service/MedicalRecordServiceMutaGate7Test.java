package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.MedicalRecord;
import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.mapper.MedicalRecordMapper;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.MedicalRecordRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class MedicalRecordServiceMutaGate7Test {

    @Test
    void listForPatientReturnsMappedPage() throws Exception {
        MedicalRecordRepository recordRepository = mock(MedicalRecordRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        MedicalRecordMapper mapper = mock(MedicalRecordMapper.class);

        MedicalRecordService service =
                new MedicalRecordService(recordRepository, patientRepository, doctorRepository, mapper);

        AppUserDetails caller = mock(AppUserDetails.class);
        Object adminRole = null;
        for (Object constant : AppUserDetails.class.getMethod("getRole")
                .getReturnType().getEnumConstants()) {
            if (((Enum<?>) constant).name().equals("ADMIN")) {
                adminRole = constant;
            }
        }
        assertNotNull(adminRole);
        doReturn(adminRole).when(caller).getRole();

        Long patientId = 5L;
        Pageable pageable = PageRequest.of(0, 10);
        MedicalRecord record = new MedicalRecord();
        MedicalRecordResponse response =
                new MedicalRecordResponse(1L, patientId, "P", 2L, "D", "dx", "tx", "notes", null);

        when(patientRepository.existsById(patientId)).thenReturn(true);
        when(recordRepository.findByPatientId(patientId, pageable))
                .thenReturn(new PageImpl<>(List.of(record), pageable, 1));
        when(mapper.toResponse(any(MedicalRecord.class))).thenReturn(response);

        Page<MedicalRecordResponse> result = service.listForPatient(patientId, caller, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertSame(response, result.getContent().get(0));
    }
}
