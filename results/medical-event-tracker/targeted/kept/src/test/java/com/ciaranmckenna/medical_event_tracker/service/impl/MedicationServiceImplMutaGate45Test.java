package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationServiceImplMutaGate45Test {

    @Test
    void updateMedicationReturnsResponseReflectingUpdatedValues() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByIdAndActiveTrue":
                            return Optional.of(medication);
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return false;
                        case "save":
                            return args[0];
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
                "Ibuprofen",
                "Ibuprofen Generic",
                Medication.MedicationType.CAPSULE,
                new BigDecimal("200.5"),
                "mg",
                "Acme Pharma",
                "Pain relief");

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertNotNull(response);
        assertEquals("Ibuprofen", response.name());
        assertEquals("Ibuprofen Generic", response.genericName());
        assertEquals(Medication.MedicationType.CAPSULE, response.type());
        assertEquals(new BigDecimal("200.5"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("Acme Pharma", response.manufacturer());
        assertEquals("Pain relief", response.description());
    }
}
