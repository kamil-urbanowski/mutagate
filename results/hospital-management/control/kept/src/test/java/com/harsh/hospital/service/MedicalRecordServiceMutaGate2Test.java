package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

class MedicalRecordServiceMutaGate2Test {

    static class StubCaller extends AppUserDetails {
        StubCaller() {
            super(null);
        }

        @Override
        public Long getDoctorId() {
            return 9L;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, java.util.function.BiFunction<String, Object[], Object> handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[] {type},
                (p, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        switch (method.getName()) {
                            case "hashCode":
                                return System.identityHashCode(p);
                            case "equals":
                                return p == args[0];
                            default:
                                return type.getSimpleName() + "Proxy";
                        }
                    }
                    return handler.apply(method.getName(), args);
                });
    }

    @Test
    void constructorWiresEachDependencyToItsOwnRole() {
        List<String> calls = new ArrayList<>();
        Patient patient = new Patient();
        Doctor doctor = new Doctor();
        MedicalRecordResponse response =
                new MedicalRecordResponse(1L, 5L, "P", 9L, "D", "flu", "rest", "n", null);
        List<MedicalRecord> saved = new ArrayList<>();

        PatientRepository patientRepo = proxy(PatientRepository.class, (name, args) -> {
            calls.add("patient." + name + ":" + args[0]);
            return "findById".equals(name) ? Optional.of(patient) : null;
        });
        DoctorRepository doctorRepo = proxy(DoctorRepository.class, (name, args) -> {
            calls.add("doctor." + name + ":" + args[0]);
            return "findById".equals(name) ? Optional.of(doctor) : null;
        });
        MedicalRecordRepository recordRepo = proxy(MedicalRecordRepository.class, (name, args) -> {
            calls.add("record." + name);
            if ("save".equals(name)) {
                saved.add((MedicalRecord) args[0]);
                return args[0];
            }
            return null;
        });
        MedicalRecordMapper mapper = proxy(MedicalRecordMapper.class, (name, args) -> {
            calls.add("mapper." + name);
            return response;
        });

        MedicalRecordService service = new MedicalRecordService(recordRepo, patientRepo, doctorRepo, mapper);

        AppUserDetails caller = new ObjenesisStd().newInstance(StubCaller.class);

        MedicalRecordResponse result =
                service.create(new MedicalRecordRequest(5L, "flu", "rest", "n"), caller);

        assertSame(response, result);
        assertEquals(
                List.of("patient.findById:5", "doctor.findById:9", "record.save", "mapper.toResponse"),
                calls);
        assertEquals(1, saved.size());
        assertSame(patient, saved.get(0).getPatient());
        assertSame(doctor, saved.get(0).getDoctor());
        assertEquals("flu", saved.get(0).getDiagnosis());
    }
}
