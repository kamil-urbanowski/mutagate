package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.MedicalRecord;
import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordResponse;
import com.harsh.hospital.mapper.MedicalRecordMapper;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.MedicalRecordRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.objenesis.ObjenesisStd;

class MedicalRecordServiceMutaGate3Test {

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static AppUserDetails adminCaller() throws Exception {
        AppUserDetails details = new ObjenesisStd().newInstance(AppUserDetails.class);
        for (Field f : AppUserDetails.class.getDeclaredFields()) {
            if (f.getType().isEnum()) {
                f.setAccessible(true);
                f.set(details, Enum.valueOf((Class) f.getType(), "ADMIN"));
            }
        }
        return details;
    }

    @Test
    void listForPatientChecksExistenceAndMapsPagedRecords() throws Exception {
        List<String> calls = new ArrayList<>();
        Pageable pageable = PageRequest.of(1, 5);
        MedicalRecord r1 = MedicalRecord.builder().build();
        MedicalRecord r2 = MedicalRecord.builder().build();
        Page<MedicalRecord> repoPage = new PageImpl<>(List.of(r1, r2), pageable, 12);

        PatientRepository patientRepo = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {PatientRepository.class}, (p, m, a) -> {
                    if (m.getName().equals("existsById")) {
                        calls.add("exists:" + a[0]);
                        return true;
                    }
                    throw new UnsupportedOperationException(m.getName());
                });

        MedicalRecordRepository recordRepo = (MedicalRecordRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {MedicalRecordRepository.class}, (p, m, a) -> {
                    if (m.getName().equals("findByPatientId")) {
                        calls.add("find:" + a[0]);
                        assertSame(pageable, a[1]);
                        return repoPage;
                    }
                    throw new UnsupportedOperationException(m.getName());
                });

        DoctorRepository doctorRepo = (DoctorRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {DoctorRepository.class}, (p, m, a) -> {
                    throw new UnsupportedOperationException(m.getName());
                });

        MedicalRecordResponse resp1 = new MedicalRecordResponse(
                1L, 42L, "Pat", 7L, "Doc", "Flu", "Rest", "n1", Instant.EPOCH);
        MedicalRecordResponse resp2 = new MedicalRecordResponse(
                2L, 42L, "Pat", 7L, "Doc", "Cold", "Fluids", "n2", Instant.EPOCH);

        MedicalRecordMapper mapper = (MedicalRecordMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {MedicalRecordMapper.class}, (p, m, a) -> {
                    if (m.getName().equals("toResponse")) {
                        if (a[0] == r1) {
                            return resp1;
                        }
                        if (a[0] == r2) {
                            return resp2;
                        }
                    }
                    throw new UnsupportedOperationException(m.getName());
                });

        MedicalRecordService service = new MedicalRecordService(recordRepo, patientRepo, doctorRepo, mapper);

        Page<MedicalRecordResponse> result = service.listForPatient(42L, adminCaller(), pageable);

        assertEquals(List.of(resp1, resp2), result.getContent());
        assertEquals(12, result.getTotalElements());
        assertEquals(1, result.getNumber());
        assertEquals(5, result.getSize());
        assertEquals(List.of("exists:42", "find:42"), calls);
    }
}
