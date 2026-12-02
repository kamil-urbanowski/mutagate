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

class MedicationServiceImplMutaGate39Test {

    @Test
    void updateMedicationAppliesNewGenericName() {
        Medication medication = new Medication("Panadol", Medication.MedicationType.TABLET);
        medication.setGenericName("OldGeneric");

        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "findByIdAndActiveTrue":
                    return Optional.of(medication);
                case "save":
                    return args[0];
                case "toString":
                    return "RepositoryStub";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        };

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                handler);

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                null, "NewGeneric", null, null, null, null, null);

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertEquals("NewGeneric", medication.getGenericName());
        assertEquals("NewGeneric", response.genericName());
        assertEquals("Panadol", response.name());
    }
}
