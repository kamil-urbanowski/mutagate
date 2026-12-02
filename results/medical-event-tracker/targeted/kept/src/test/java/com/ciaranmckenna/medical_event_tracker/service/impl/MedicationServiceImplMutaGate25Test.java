package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationServiceImplMutaGate25Test {

    @Test
    void searchMedicationsDelegatesCorrectlyForBlankAndNonBlankTerms() {
        List<String> calls = new ArrayList<>();
        Medication aspirin = new Medication("Aspirin", Medication.MedicationType.TABLET);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByActiveTrue":
                            calls.add("findByActiveTrue");
                            return new ArrayList<Medication>();
                        case "findByNameContaining":
                            calls.add("findByNameContaining:" + args[0]);
                            return List.of(aspirin);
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

        // null term -> all active medications
        List<MedicationResponse> nullResult = service.searchMedications(null);
        assertEquals(0, nullResult.size());
        assertEquals(List.of("findByActiveTrue"), calls);

        // blank term -> all active medications
        calls.clear();
        List<MedicationResponse> blankResult = service.searchMedications("   ");
        assertEquals(0, blankResult.size());
        assertEquals(List.of("findByActiveTrue"), calls);

        // real term -> trimmed search, not the all-active query
        calls.clear();
        List<MedicationResponse> searchResult = service.searchMedications("  aspirin ");
        assertEquals(1, searchResult.size());
        assertEquals("Aspirin", searchResult.get(0).name());
        assertEquals(List.of("findByNameContaining:aspirin"), calls);
    }
}
