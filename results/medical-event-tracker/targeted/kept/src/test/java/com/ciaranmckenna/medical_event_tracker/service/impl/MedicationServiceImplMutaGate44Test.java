package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationServiceImplMutaGate44Test {

    private static MedicationRepository repositoryReturning(Medication medication) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "findByIdAndActiveTrue":
                    return Optional.of(medication);
                case "save":
                    return args[0];
                case "toString":
                    return "FakeMedicationRepository";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        };
        return (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                handler);
    }

    @Test
    void updateMedicationAppliesNewDescription() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setDescription("Old description");

        MedicationServiceImpl service = new MedicationServiceImpl(repositoryReturning(medication));

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                null, null, null, null, null, null, "New description");

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertEquals("New description", medication.getDescription());
        assertEquals("New description", response.description());
        assertEquals("Aspirin", response.name());
    }
}
