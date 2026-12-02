package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationServiceImplMutaGate2Test {

    @Test
    void createMedicationSetsNameOnSavedEntityAndResponse() {
        AtomicReference<Medication> saved = new AtomicReference<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return false;
                        case "save":
                            saved.set((Medication) args[0]);
                            return args[0];
                        case "toString":
                            return "stubRepository";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        CreateMedicationRequest request = new CreateMedicationRequest(
                "Aspirin",
                "Acetylsalicylic acid",
                Medication.MedicationType.TABLET,
                new BigDecimal("100.000"),
                "mg",
                "Bayer",
                "Pain relief");

        MedicationResponse response = service.createMedication(request);

        assertNotNull(saved.get());
        assertEquals("Aspirin", saved.get().getName());
        assertEquals("Aspirin", response.name());
    }
}
