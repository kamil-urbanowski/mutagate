package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate21Test {

    @Test
    void medicationExistsByNameReturnsTrueWhenRepositoryReportsExistenceAndPassesTrimmedName() {
        List<String> received = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("existsByNameIgnoreCaseAndActiveTrue")) {
                        received.add((String) args[0]);
                        return true;
                    }
                    if (method.getName().equals("toString")) {
                        return "RepositoryStub";
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        boolean result = service.medicationExistsByName("  Aspirin  ");

        assertTrue(result);
        assertEquals(List.of("Aspirin"), received);
    }
}
