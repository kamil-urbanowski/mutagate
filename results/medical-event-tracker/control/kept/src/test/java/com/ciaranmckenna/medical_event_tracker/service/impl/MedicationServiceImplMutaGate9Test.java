package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate9Test {

    private static class RepoState {
        final List<String> calls = new ArrayList<>();
        boolean result = true;
    }

    private MedicationRepository repo(RepoState state) {
        return (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            state.calls.add((String) args[0]);
                            return state.result;
                        case "toString":
                            return "stubRepo";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    @Test
    void medicationExistsByNameTrimsInputAndSkipsRepositoryForBlankNames() {
        RepoState state = new RepoState();
        MedicationServiceImpl service = new MedicationServiceImpl(repo(state));

        // null and blank names short-circuit to false without touching the repository
        assertFalse(service.medicationExistsByName(null));
        assertFalse(service.medicationExistsByName(""));
        assertFalse(service.medicationExistsByName("   \t "));
        assertTrue(state.calls.isEmpty());

        // padded name is trimmed before the repository lookup; result is propagated
        state.result = true;
        assertTrue(service.medicationExistsByName("  Aspirin  "));
        assertEquals(List.of("Aspirin"), state.calls);

        state.result = false;
        assertFalse(service.medicationExistsByName("\tIbuprofen\n"));
        assertEquals(List.of("Aspirin", "Ibuprofen"), state.calls);
    }
}
