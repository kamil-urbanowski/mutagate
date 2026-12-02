package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationServiceImplMutaGate38Test {

    @Test
    void updateMedicationChangesName() {
        Medication existing = new Medication("OldName", Medication.MedicationType.TABLET);
        AtomicReference<Medication> saved = new AtomicReference<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByIdAndActiveTrue":
                            return Optional.of(existing);
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return false;
                        case "save":
                            saved.set((Medication) args[0]);
                            return args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "stubRepository";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                "NewName", null, null, null, null, null, null);

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertNotNull(saved.get());
        assertEquals("NewName", saved.get().getName());
        assertEquals("NewName", response.name());
    }
}
