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

class MedicationServiceImplMutaGate42Test {

    @Test
    void updateMedicationAppliesNewUnit() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setUnit("mg");

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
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
                            if (method.getReturnType() == boolean.class) {
                                return false;
                            }
                            return null;
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                null, null, null, null, "ml", null, null);

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertEquals("ml", medication.getUnit());
        assertEquals("ml", response.unit());
        assertEquals("Aspirin", response.name());
    }
}
