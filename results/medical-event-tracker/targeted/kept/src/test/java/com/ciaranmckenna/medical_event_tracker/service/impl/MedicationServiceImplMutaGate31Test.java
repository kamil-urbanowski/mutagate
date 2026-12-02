package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MedicationServiceImplMutaGate31Test {

    @Test
    void updateMedicationRejectsChangedNameOnlyWhenNameAlreadyExists() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        AtomicBoolean nameExists = new AtomicBoolean(true);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByIdAndActiveTrue":
                            return Optional.of(medication);
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return nameExists.get();
                        case "save":
                            return args[0];
                        case "toString":
                            return "RepositoryProxy";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);
        UUID id = UUID.randomUUID();
        UpdateMedicationRequest request =
                new UpdateMedicationRequest("Ibuprofen", null, null, null, null, null, null);

        // Name changes and another active medication already has it: must be rejected
        assertThrows(IllegalArgumentException.class, () -> service.updateMedication(id, request));
        assertEquals("Aspirin", medication.getName());

        // Name changes and nobody else has it: must succeed
        nameExists.set(false);
        MedicationResponse response = service.updateMedication(id, request);
        assertEquals("Ibuprofen", response.name());
        assertEquals("Ibuprofen", medication.getName());
    }
}
