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
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationServiceImplMutaGate34Test {

    @Test
    void updateMedicationAppliesProvidedStrengthAndKeepsOtherFields() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setStrength(new BigDecimal("10.000"));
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

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        BigDecimal newStrength = new BigDecimal("25.500");
        UpdateMedicationRequest request = new UpdateMedicationRequest(
                null, null, null, newStrength, null, null, null);

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertEquals(newStrength, response.strength());
        assertEquals(newStrength, medication.getStrength());
        assertEquals("mg", response.unit());
        assertEquals("Aspirin", response.name());
        assertSame(Medication.MedicationType.TABLET, response.type());
    }
}
