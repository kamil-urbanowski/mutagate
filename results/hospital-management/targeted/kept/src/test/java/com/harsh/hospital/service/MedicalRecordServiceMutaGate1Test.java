package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.dto.MedicalRecordDtos.MedicalRecordRequest;
import com.harsh.hospital.exception.BusinessRuleException;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.MedicalRecordMapper;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.MedicalRecordRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;

class MedicalRecordServiceMutaGate1Test {

    static class StubCaller extends AppUserDetails {
        Long doctorId;

        StubCaller() {
            super(null);
        }

        @Override
        public Long getDoctorId() {
            return doctorId;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T emptyRepo(Class<T> type) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, (proxy, method, args) -> {
                    if (method.getName().equals("findById")) {
                        return Optional.empty();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    private static StubCaller caller(Long doctorId) {
        StubCaller c = new ObjenesisStd().newInstance(StubCaller.class);
        c.doctorId = doctorId;
        return c;
    }

    @Test
    void createRejectsNonDoctorAndProceedsForDoctor() {
        MedicalRecordService service = new MedicalRecordService(
                emptyRepo(MedicalRecordRepository.class),
                emptyRepo(PatientRepository.class),
                emptyRepo(DoctorRepository.class),
                (MedicalRecordMapper) null);
        MedicalRecordRequest request = new MedicalRecordRequest(1L, "diagnosis", "treatment", "notes");

        // No doctor id: must be rejected by the business rule before any lookup.
        assertThrows(BusinessRuleException.class, () -> service.create(request, caller(null)));

        // Doctor id present: passes the guard, then fails on the missing patient.
        assertThrows(NotFoundException.class, () -> service.create(request, caller(5L)));
    }
}
