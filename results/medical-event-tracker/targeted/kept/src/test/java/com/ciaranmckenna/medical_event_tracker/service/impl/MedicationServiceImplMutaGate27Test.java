package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MedicationServiceImplMutaGate27Test {

    @Test
    void searchMedicationsReturnsMappedResultsFromRepository() {
        List<String> receivedTerms = new ArrayList<>();

        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByNameContaining":
                            receivedTerms.add((String) args[0]);
                            return List.of(first, second);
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

        List<MedicationResponse> result = service.searchMedications("  asp  ");

        assertEquals(List.of("asp"), receivedTerms);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
        assertEquals("Aspirin", result.get(0).name());
        assertEquals(Medication.MedicationType.TABLET, result.get(0).type());
        assertEquals("Ibuprofen", result.get(1).name());
        assertEquals(Medication.MedicationType.CAPSULE, result.get(1).type());
    }
}
