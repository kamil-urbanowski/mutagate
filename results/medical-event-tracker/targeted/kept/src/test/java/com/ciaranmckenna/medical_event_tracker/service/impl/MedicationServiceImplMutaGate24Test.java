package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate24Test {

    @Test
    void searchMedicationsUsesTrimmedTermForNonBlankAndFallsBackToAllForBlankOrNull() {
        List<String> calls = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByNameContaining":
                            calls.add("findByNameContaining:" + args[0]);
                            return List.of(new Medication("Aspirin", Medication.MedicationType.TABLET));
                        case "findByActiveTrue":
                            calls.add("findByActiveTrue");
                            return List.of(new Medication("Other", Medication.MedicationType.CAPSULE));
                        case "toString":
                            return "repositoryStub";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        // Non-blank term: must query by trimmed term, not return all
        List<MedicationResponse> found = service.searchMedications("  asp ");
        assertEquals(1, found.size());
        assertEquals("Aspirin", found.get(0).name());
        assertEquals(List.of("findByNameContaining:asp"), calls);

        // Blank term: must fall back to all active medications
        calls.clear();
        List<MedicationResponse> blank = service.searchMedications("   ");
        assertEquals(1, blank.size());
        assertEquals("Other", blank.get(0).name());
        assertEquals(List.of("findByActiveTrue"), calls);

        // Null term: must also fall back to all active medications
        calls.clear();
        List<MedicationResponse> nullTerm = service.searchMedications(null);
        assertEquals(1, nullTerm.size());
        assertEquals("Other", nullTerm.get(0).name());
        assertTrue(calls.contains("findByActiveTrue"));
        assertEquals(1, calls.size());
    }
}
