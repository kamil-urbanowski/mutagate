package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationServiceImplMutaGate3Test {

    private static class RepoState {
        final List<String> calls = new ArrayList<>();
        final List<Object> searchArgs = new ArrayList<>();
        final List<Medication> searchResult = new ArrayList<>();
        final List<Medication> allActive = new ArrayList<>();
    }

    private MedicationRepository repo(RepoState state) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "findByNameContaining":
                    state.calls.add("findByNameContaining");
                    state.searchArgs.add(args[0]);
                    return state.searchResult;
                case "findByActiveTrue":
                    state.calls.add("findByActiveTrue");
                    return state.allActive;
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        };
        return (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                handler);
    }

    @Test
    void searchTrimsTermAndFallsBackToAllActiveWhenBlank() {
        RepoState state = new RepoState();
        state.searchResult.add(new Medication("Aspirin", Medication.MedicationType.TABLET));
        state.searchResult.add(new Medication("Aspirin Plus", Medication.MedicationType.CAPSULE));
        state.allActive.add(new Medication("Ibuprofen", Medication.MedicationType.LIQUID));

        MedicationServiceImpl service = new MedicationServiceImpl(repo(state));

        // Non-blank term: trimmed before hitting repository, results mapped in order
        List<MedicationResponse> found = service.searchMedications("  asp  ");
        assertEquals(2, found.size());
        assertEquals("Aspirin", found.get(0).name());
        assertEquals(Medication.MedicationType.TABLET, found.get(0).type());
        assertEquals("Aspirin Plus", found.get(1).name());
        assertEquals(Medication.MedicationType.CAPSULE, found.get(1).type());
        assertEquals(List.of("findByNameContaining"), state.calls);
        assertEquals(List.of((Object) "asp"), state.searchArgs);

        // Whitespace-only term: falls back to all active, no search call
        state.calls.clear();
        List<MedicationResponse> blank = service.searchMedications("   \t ");
        assertEquals(1, blank.size());
        assertEquals("Ibuprofen", blank.get(0).name());
        assertEquals(List.of("findByActiveTrue"), state.calls);

        // Null term: same fallback
        state.calls.clear();
        List<MedicationResponse> nullTerm = service.searchMedications(null);
        assertEquals(1, nullTerm.size());
        assertEquals("Ibuprofen", nullTerm.get(0).name());
        assertEquals(List.of("findByActiveTrue"), state.calls);

        // Empty string: same fallback
        state.calls.clear();
        List<MedicationResponse> empty = service.searchMedications("");
        assertEquals(1, empty.size());
        assertEquals(List.of("findByActiveTrue"), state.calls);
    }
}
