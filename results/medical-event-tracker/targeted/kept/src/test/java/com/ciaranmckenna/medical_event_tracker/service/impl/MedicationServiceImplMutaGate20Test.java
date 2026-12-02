package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate20Test {

    @Test
    void medicationExistsByNameHandlesNullBlankAndTrimmedNames() {
        List<String> calls = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            calls.add((String) args[0]);
                            return true;
                        case "toString":
                            return "stubRepository";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        assertFalse(service.medicationExistsByName(null));
        assertFalse(service.medicationExistsByName(""));
        assertFalse(service.medicationExistsByName("   "));
        assertEquals(0, calls.size());

        assertTrue(service.medicationExistsByName("  Aspirin "));
        assertEquals(List.of("Aspirin"), calls);
    }
}
