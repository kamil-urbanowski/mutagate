package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.exception.NotFoundException;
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

class MedicalRecordServiceMutaGate5Test {

    @Test
    void listForPatientThrowsWhenPatientMissingAndReturnsPageWhenPresent() throws Exception {
        MedicalRecordRepository recordRepository = mock(MedicalRecordRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        MedicalRecordMapper mapper = mock(MedicalRecordMapper.class);

        MedicalRecordService service =
                new MedicalRecordService(recordRepository, patientRepository, doctorRepository, mapper);

        AppUserDetails caller = mock(AppUserDetails.class);
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object admin = null;
        for (Object constant : roleType.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals("ADMIN")) {
                admin = constant;
            }
        }
        doReturn(admin).when(caller).getRole();

        Pageable pageable = PageRequest.of(0, 10);

        // Missing patient: must raise NotFoundException and never query records.
        when(patientRepository.existsById(1L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> service.listForPatient(1L, caller, pageable));
        verify(recordRepository, never()).findByPatientId(any(), any());

        // Existing patient: returns the (empty) page from the repository.
        when(patientRepository.existsById(2L)).thenReturn(true);
        when(recordRepository.findByPatientId(2L, pageable)).thenReturn(new PageImpl<>(List.of()));
        Page<MedicalRecordResponse> result = service.listForPatient(2L, caller, pageable);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(recordRepository).findByPatientId(2L, pageable);
    }
}
