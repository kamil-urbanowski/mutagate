package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordRequest;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.MedicalRecordMapper;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.MedicalRecordRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MedicalRecordServiceMutaGate3Test {

    @Test
    void createThrowsNotFoundExceptionWhenPatientMissing() {
        MedicalRecordRepository recordRepository = mock(MedicalRecordRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        MedicalRecordMapper mapper = mock(MedicalRecordMapper.class);

        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        AppUserDetails caller = mock(AppUserDetails.class);
        when(caller.getDoctorId()).thenReturn(5L);

        MedicalRecordService service =
                new MedicalRecordService(recordRepository, patientRepository, doctorRepository, mapper);

        MedicalRecordRequest request = new MedicalRecordRequest(99L, "Flu", "Rest", "Notes");

        assertThrows(NotFoundException.class, () -> service.create(request, caller));
    }
}
