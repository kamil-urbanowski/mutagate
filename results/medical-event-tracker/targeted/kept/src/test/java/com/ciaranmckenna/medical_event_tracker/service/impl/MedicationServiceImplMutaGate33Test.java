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
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationServiceImplMutaGate33Test {

    @Test
    void updateMedicationAppliesNewTypeWhenProvided() {
        Medication existing = new Medication("Aspirin", Medication.MedicationType.TABLET);

        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "findByIdAndActiveTrue":
                    return Optional.of(existing);
                case "save":
                    return args[0];
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        };

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                handler);

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                null, null, Medication.MedicationType.LIQUID, null, null, null, null);

        MedicationResponse response = service.updateMedication(UUID.randomUUID(), request);

        assertEquals(Medication.MedicationType.LIQUID, existing.getType());
        assertEquals(Medication.MedicationType.LIQUID, response.type());
        assertEquals("Aspirin", response.name());
        assertSame(Medication.MedicationType.LIQUID, response.type());
    }
}
