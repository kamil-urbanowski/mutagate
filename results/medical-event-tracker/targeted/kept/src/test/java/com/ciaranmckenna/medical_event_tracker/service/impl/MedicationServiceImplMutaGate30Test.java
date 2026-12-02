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
import static org.junit.jupiter.api.Assertions.assertThrows;

class MedicationServiceImplMutaGate30Test {

    @Test
    void updateMedicationChecksDuplicateOnlyWhenNameActuallyChanges() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByIdAndActiveTrue":
                            return Optional.of(medication);
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return true;
                        case "save":
                            return args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "FakeMedicationRepository";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);
        UUID id = UUID.randomUUID();

        // Different name that already exists: must be rejected
        UpdateMedicationRequest differentName =
                new UpdateMedicationRequest("Ibuprofen", null, null, null, null, null, null);
        assertThrows(IllegalArgumentException.class, () -> service.updateMedication(id, differentName));
        assertEquals("Aspirin", medication.getName());

        // Same name (different case): no duplicate check failure, name is updated
        UpdateMedicationRequest sameNameDifferentCase =
                new UpdateMedicationRequest("aspirin", null, null, null, null, null, null);
        MedicationResponse response = service.updateMedication(id, sameNameDifferentCase);
        assertEquals("aspirin", response.name());
        assertEquals("aspirin", medication.getName());
    }
}
