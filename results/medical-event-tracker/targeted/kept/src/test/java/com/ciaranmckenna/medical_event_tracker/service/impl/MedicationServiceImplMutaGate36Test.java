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

class MedicationServiceImplMutaGate36Test {

    private static MedicationRepository repositoryReturning(Medication medication) {
        return (MedicationRepository) Proxy.newProxyInstance(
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
    }

    @Test
    void updateMedicationSetsManufacturerOnlyWhenProvided() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setManufacturer("Old Maker");

        MedicationServiceImpl service = new MedicationServiceImpl(repositoryReturning(medication));
        UUID id = UUID.randomUUID();

        UpdateMedicationRequest withManufacturer =
                new UpdateMedicationRequest(null, null, null, null, null, "New Maker", null);
        MedicationResponse first = service.updateMedication(id, withManufacturer);

        assertEquals("New Maker", first.manufacturer());
        assertEquals("New Maker", medication.getManufacturer());

        UpdateMedicationRequest withoutManufacturer =
                new UpdateMedicationRequest(null, null, null, null, null, null, null);
        MedicationResponse second = service.updateMedication(id, withoutManufacturer);

        assertEquals("New Maker", second.manufacturer());
        assertEquals("New Maker", medication.getManufacturer());
    }
}
