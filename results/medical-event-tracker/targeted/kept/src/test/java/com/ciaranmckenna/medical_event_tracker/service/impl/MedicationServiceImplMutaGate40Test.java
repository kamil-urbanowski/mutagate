package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationServiceImplMutaGate40Test {

    @Test
    void updateMedicationAppliesNewType() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByIdAndActiveTrue":
                            return Optional.of(medication);
                        case "save":
                            return args[0];
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return false;
                        case "toString":
                            return "MedicationRepositoryStub";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                null, null, Medication.MedicationType.CAPSULE, null, null, null, null);

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertEquals(Medication.MedicationType.CAPSULE, medication.getType());
        assertEquals(Medication.MedicationType.CAPSULE, response.type());
    }
}
