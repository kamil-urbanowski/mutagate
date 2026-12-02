package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate1Test {

    private static MedicationRepository repository(boolean exists, List<Medication> saved) {
        return (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return exists;
                        case "save":
                            saved.add((Medication) args[0]);
                            return args[0];
                        case "toString":
                            return "repositoryStub";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });
    }

    @Test
    void createMedicationRejectsDuplicateAndSavesWhenNameIsFree() {
        CreateMedicationRequest request = new CreateMedicationRequest(
                "Aspirin", "Acetylsalicylic acid", Medication.MedicationType.TABLET,
                new BigDecimal("100.000"), "mg", "Bayer", "Pain relief");

        // Name already exists: must throw and must not save
        List<Medication> savedWhenDuplicate = new ArrayList<>();
        MedicationServiceImpl duplicateService =
                new MedicationServiceImpl(repository(true, savedWhenDuplicate));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> duplicateService.createMedication(request));
        assertEquals("Medication with name 'Aspirin' already exists", ex.getMessage());
        assertTrue(savedWhenDuplicate.isEmpty());

        // Name is free: must save and return the response
        List<Medication> savedWhenFree = new ArrayList<>();
        MedicationServiceImpl freeService =
                new MedicationServiceImpl(repository(false, savedWhenFree));
        MedicationResponse response = freeService.createMedication(request);
        assertEquals(1, savedWhenFree.size());
        assertEquals("Aspirin", response.name());
        assertEquals("Acetylsalicylic acid", response.genericName());
        assertEquals(Medication.MedicationType.TABLET, response.type());
        assertTrue(response.active());
    }
}
