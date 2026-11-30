package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import com.harsh.hospital.mapper.MedicalRecordMapper;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.MedicalRecordRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class MedicalRecordServiceMutaGate6Test {

    @Test
    void patientCannotListAnotherPatientsRecords() throws Exception {
        MedicalRecordRepository recordRepository = mock(MedicalRecordRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        MedicalRecordMapper mapper = mock(MedicalRecordMapper.class);

        doReturn(true).when(patientRepository).existsById(1L);
        doReturn(Page.empty()).when(recordRepository).findByPatientId(any(Long.class), any(Pageable.class));

        AppUserDetails caller = mock(AppUserDetails.class);
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object patientRole = null;
        for (Object constant : roleType.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals("PATIENT")) {
                patientRole = constant;
            }
        }
        doReturn(patientRole).when(caller).getRole();
        doReturn(2L).when(caller).getPatientId();

        MedicalRecordService service =
                new MedicalRecordService(recordRepository, patientRepository, doctorRepository, mapper);

        assertThrows(
                RuntimeException.class,
                () -> service.listForPatient(1L, caller, PageRequest.of(0, 10)));
    }
}
