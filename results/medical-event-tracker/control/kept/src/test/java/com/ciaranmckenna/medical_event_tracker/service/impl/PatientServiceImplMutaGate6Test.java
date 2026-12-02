package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientServiceImplMutaGate6Test {

    @Test
    void getAllPatients_includesInactivePatientsInOrderWithPerPatientMedicationCounts() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Patient active = new Patient("Alice", "Active", LocalDate.of(1990, 1, 1), Patient.Gender.FEMALE, user);
        Patient inactive = new Patient("Bob", "Inactive", LocalDate.of(1980, 2, 2), Patient.Gender.MALE, user);
        inactive.softDelete();

        List<Object> findByUserArgs = new ArrayList<>();
        List<Object> countArgs = new ArrayList<>();
        List<String> calledRepoMethods = new ArrayList<>();

        InvocationHandler patientRepoHandler = (proxy, method, args) -> {
            calledRepoMethods.add(method.getName());
            if (method.getName().equals("findByUser")) {
                findByUserArgs.add(args[0]);
                return List.of(active, inactive);
            }
            if (method.getName().equals("hashCode")) {
                return System.identityHashCode(proxy);
            }
            if (method.getName().equals("equals")) {
                return proxy == args[0];
            }
            if (method.getName().equals("toString")) {
                return "patientRepoProxy";
            }
            throw new UnsupportedOperationException(method.getName());
        };

        InvocationHandler medRepoHandler = (proxy, method, args) -> {
            if (method.getName().equals("countByPatientAndActiveTrue")) {
                countArgs.add(args[0]);
                return args[0] == active ? 4L : 7L;
            }
            if (method.getName().equals("hashCode")) {
                return System.identityHashCode(proxy);
            }
            if (method.getName().equals("equals")) {
                return proxy == args[0];
            }
            if (method.getName().equals("toString")) {
                return "medRepoProxy";
            }
            throw new UnsupportedOperationException(method.getName());
        };

        PatientRepository patientRepository = (PatientRepository) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{PatientRepository.class}, patientRepoHandler);
        PatientMedicationRepository medRepository = (PatientMedicationRepository) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{PatientMedicationRepository.class}, medRepoHandler);

        PatientServiceImpl service = new PatientServiceImpl(patientRepository, medRepository);

        List<PatientResponse> responses = service.getAllPatients(user);

        assertEquals(1, findByUserArgs.size());
        assertSame(user, findByUserArgs.get(0));
        assertEquals(List.of("findByUser"), calledRepoMethods);

        assertEquals(2, responses.size());
        assertEquals(2, countArgs.size());
        assertSame(active, countArgs.get(0));
        assertSame(inactive, countArgs.get(1));

        assertEquals("Alice", responses.get(0).firstName());
        assertTrue(responses.get(0).active());
        assertEquals(4, responses.get(0).activeMedicationCount());

        assertEquals("Bob", responses.get(1).firstName());
        assertFalse(responses.get(1).active());
        assertEquals(7, responses.get(1).activeMedicationCount());
    }
}
