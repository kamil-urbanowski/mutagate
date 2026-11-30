package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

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
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;

class MedicalRecordServiceMutaGate1Test {

    /** Caller stub; instantiated without running the parent constructor. */
    public static class StubCaller extends AppUserDetails {
        Long doctorId;

        StubCaller() {
            super(null);
        }

        @Override
        public Long getDoctorId() {
            return doctorId;
        }
    }

    @Test
    void createPersistsRecordWithLookedUpPatientDoctorAndRequestFieldsAndReturnsMappedSavedRecord() {
        Patient patient = new Patient();
        Doctor doctor = new Doctor();
        List<Object> patientLookups = new ArrayList<>();
        List<Object> doctorLookups = new ArrayList<>();
        List<MedicalRecord> savedArgs = new ArrayList<>();
        List<MedicalRecord> mapperArgs = new ArrayList<>();
        MedicalRecord persisted = new MedicalRecord();
        MedicalRecordResponse expected =
                new MedicalRecordResponse(1L, 5L, "p", 9L, "d", "flu", "rest", "n", null);

        PatientRepository patientRepo = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {PatientRepository.class}, (proxy, m, args) -> {
                    if (m.getName().equals("findById")) {
                        patientLookups.add(args[0]);
                        return Optional.of(patient);
                    }
                    throw new UnsupportedOperationException(m.getName());
                });
        DoctorRepository doctorRepo = (DoctorRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {DoctorRepository.class}, (proxy, m, args) -> {
                    if (m.getName().equals("findById")) {
                        doctorLookups.add(args[0]);
                        return Optional.of(doctor);
                    }
                    throw new UnsupportedOperationException(m.getName());
                });
        MedicalRecordRepository recordRepo = (MedicalRecordRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {MedicalRecordRepository.class}, (proxy, m, args) -> {
                    if (m.getName().equals("save")) {
                        savedArgs.add((MedicalRecord) args[0]);
                        return persisted;
                    }
                    throw new UnsupportedOperationException(m.getName());
                });
        MedicalRecordMapper mapper = (MedicalRecordMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {MedicalRecordMapper.class}, (proxy, m, args) -> {
                    if (m.getName().equals("toResponse")) {
                        mapperArgs.add((MedicalRecord) args[0]);
                        return expected;
                    }
                    throw new UnsupportedOperationException(m.getName());
                });

        StubCaller caller = new ObjenesisStd().newInstance(StubCaller.class);
        caller.doctorId = 9L;

        MedicalRecordService service = new MedicalRecordService(recordRepo, patientRepo, doctorRepo, mapper);
        MedicalRecordResponse result =
                service.create(new MedicalRecordRequest(5L, "flu", "rest", "follow up"), caller);

        assertEquals(List.of(5L), patientLookups);
        assertEquals(List.of(9L), doctorLookups);
        assertEquals(1, savedArgs.size());
        MedicalRecord arg = savedArgs.get(0);
        assertSame(patient, arg.getPatient());
        assertSame(doctor, arg.getDoctor());
        assertEquals("flu", arg.getDiagnosis());
        assertEquals("rest", arg.getTreatment());
        assertEquals("follow up", arg.getNotes());
        assertNotSame(arg, persisted);
        assertEquals(1, mapperArgs.size());
        assertSame(persisted, mapperArgs.get(0));
        assertSame(expected, result);
    }
}
