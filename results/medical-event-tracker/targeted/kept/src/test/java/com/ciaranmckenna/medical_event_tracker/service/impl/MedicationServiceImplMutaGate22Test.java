package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate22Test {

    @Test
    void medicationExistsByNameReturnsFalseForNullOrBlankWithoutQueryingRepository() {
        List<String> queriedNames = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("existsByNameIgnoreCaseAndActiveTrue")) {
                        queriedNames.add((String) args[0]);
                        return true;
                    }
                    if (method.getName().equals("toString")) {
                        return "stubRepository";
                    }
                    if (method.getName().equals("hashCode")) {
                        return 1;
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        assertFalse(service.medicationExistsByName(null));
        assertFalse(service.medicationExistsByName(""));
        assertFalse(service.medicationExistsByName("   "));
        assertTrue(queriedNames.isEmpty());

        assertTrue(service.medicationExistsByName("  Aspirin  "));
        assertEquals(List.of("Aspirin"), queriedNames);
    }
}
