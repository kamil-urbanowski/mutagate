package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.exception.MedicationNotFoundException;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate4Test {

    private static class RepoState {
        UUID knownId;
        Medication stored;
        final List<Medication> saved = new ArrayList<>();
    }

    private MedicationRepository newRepo(RepoState state) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "findByIdAndActiveTrue":
                    if (args[0].equals(state.knownId) && state.stored != null && state.stored.isActive()) {
                        return Optional.of(state.stored);
                    }
                    return Optional.empty();
                case "save":
                    state.saved.add((Medication) args[0]);
                    return args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                case "toString":
                    return "RepoStub";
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
    void deleteMedicationSoftDeletesAndSavesOnlyWhenFound() {
        RepoState state = new RepoState();
        state.knownId = UUID.randomUUID();
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setActive(true);
        state.stored = medication;

        MedicationServiceImpl service = new MedicationServiceImpl(newRepo(state));

        service.deleteMedication(state.knownId);

        assertFalse(medication.isActive());
        assertEquals(1, state.saved.size());
        assertSame(medication, state.saved.get(0));

        // Now the medication is inactive, so a second delete must fail and not save again
        MedicationNotFoundException ex = assertThrows(MedicationNotFoundException.class,
                () -> service.deleteMedication(state.knownId));
        assertTrue(ex.getMessage().contains(state.knownId.toString()));
        assertEquals("Medication not found with ID: " + state.knownId, ex.getMessage());
        assertEquals(1, state.saved.size());

        // Unknown id also fails without saving
        UUID otherId = UUID.randomUUID();
        MedicationNotFoundException ex2 = assertThrows(MedicationNotFoundException.class,
                () -> service.deleteMedication(otherId));
        assertEquals("Medication not found with ID: " + otherId, ex2.getMessage());
        assertEquals(1, state.saved.size());
    }
}
