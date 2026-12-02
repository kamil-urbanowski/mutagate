package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.exception.MedicationNotFoundException;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MedicationServiceImplMutaGate18Test {

    @Test
    void updateMedicationThrowsMedicationNotFoundExceptionWhenMedicationMissing() {
        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByIdAndActiveTrue")) {
                        return Optional.empty();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);
        UUID id = UUID.randomUUID();
        UpdateMedicationRequest request =
                new UpdateMedicationRequest("Name", null, null, null, null, null, null);

        MedicationNotFoundException ex = assertThrows(
                MedicationNotFoundException.class,
                () -> service.updateMedication(id, request));

        assertEquals("Medication not found with ID: " + id, ex.getMessage());
    }
}
