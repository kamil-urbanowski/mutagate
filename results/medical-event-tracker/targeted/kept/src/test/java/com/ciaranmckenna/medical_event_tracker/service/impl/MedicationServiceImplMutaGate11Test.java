package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate11Test {

    @Test
    void deleteMedicationMarksMedicationInactiveBeforeSaving() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setActive(true);
        assertTrue(medication.isActive());

        UUID id = UUID.randomUUID();
        List<Medication> saved = new ArrayList<>();
        List<Boolean> activeAtSave = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByIdAndActiveTrue":
                            return Optional.of(medication);
                        case "save":
                            Medication m = (Medication) args[0];
                            saved.add(m);
                            activeAtSave.add(m.isActive());
                            return m;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "MedicationRepositoryStub";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        service.deleteMedication(id);

        assertEquals(1, saved.size());
        assertSame(medication, saved.get(0));
        assertFalse(activeAtSave.get(0));
        assertFalse(medication.isActive());
    }
}
