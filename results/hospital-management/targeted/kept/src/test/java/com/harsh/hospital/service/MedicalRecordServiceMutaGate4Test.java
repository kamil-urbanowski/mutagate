package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordRequest;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.MedicalRecordMapper;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.MedicalRecordRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MedicalRecordServiceMutaGate4Test {

    @Test
    void createThrowsNotFoundExceptionWhenDoctorDoesNotExist() {
        MedicalRecordRepository recordRepository = mock(MedicalRecordRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        MedicalRecordMapper mapper = mock(MedicalRecordMapper.class);
        AppUserDetails caller = mock(AppUserDetails.class);

        when(caller.getDoctorId()).thenReturn(2L);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(new Patient()));
        when(doctorRepository.findById(2L)).thenReturn(Optional.empty());

        MedicalRecordService service =
                new MedicalRecordService(recordRepository, patientRepository, doctorRepository, mapper);

        MedicalRecordRequest request = new MedicalRecordRequest(1L, "diagnosis", "treatment", "notes");

        assertThrows(NotFoundException.class, () -> service.create(request, caller));
    }
}
