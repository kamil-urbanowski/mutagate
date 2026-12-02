package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate23Test {

    @Test
    void medicationExistsByNameReturnsRepositoryResultForTrimmedName() {
        List<String> receivedNames = new ArrayList<>();
        boolean[] answer = {false};

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("existsByNameIgnoreCaseAndActiveTrue")) {
                        receivedNames.add((String) args[0]);
                        return answer[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        // Repository says it does not exist: must return false (mutant returns true)
        assertFalse(service.medicationExistsByName("  Aspirin  "));
        assertEquals(List.of("Aspirin"), receivedNames);

        // Repository says it exists: must return true
        answer[0] = true;
        assertTrue(service.medicationExistsByName("Aspirin"));
        assertEquals(List.of("Aspirin", "Aspirin"), receivedNames);
    }
}
