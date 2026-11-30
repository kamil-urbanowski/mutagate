package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.MedicalRecord;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordRequest;
import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.mapper.MedicalRecordMapper;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.MedicalRecordRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MedicalRecordServiceMutaGate2Test {

    @Test
    void createReturnsMappedResponseOfSavedRecord() {
        MedicalRecordRepository recordRepository = mock(MedicalRecordRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        MedicalRecordMapper mapper = mock(MedicalRecordMapper.class);

        AppUserDetails caller = mock(AppUserDetails.class);
        when(caller.getDoctorId()).thenReturn(7L);

        Patient patient = new Patient();
        Doctor doctor = new Doctor();
        when(patientRepository.findById(3L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(doctor));

        MedicalRecord saved = new MedicalRecord();
        when(recordRepository.save(any(MedicalRecord.class))).thenReturn(saved);

        MedicalRecordResponse expected = new MedicalRecordResponse(
                1L, 3L, "Pat", 7L, "Doc", "Flu", "Rest", "Notes", Instant.EPOCH);
        when(mapper.toResponse(saved)).thenReturn(expected);

        MedicalRecordService service =
                new MedicalRecordService(recordRepository, patientRepository, doctorRepository, mapper);

        MedicalRecordResponse actual =
                service.create(new MedicalRecordRequest(3L, "Flu", "Rest", "Notes"), caller);

        assertSame(expected, actual);
    }
}
