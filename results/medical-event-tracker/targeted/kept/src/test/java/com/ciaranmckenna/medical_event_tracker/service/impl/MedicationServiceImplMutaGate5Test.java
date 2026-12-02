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

class MedicationServiceImplMutaGate5Test {

    @Test
    void createMedicationPersistsAndReturnsStrength() {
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

        BigDecimal strength = new BigDecimal("12.500");
        CreateMedicationRequest request = new CreateMedicationRequest(
                "Aspirin", "Acetylsalicylic acid", Medication.MedicationType.TABLET,
                strength, "mg", "Bayer", "Pain relief");

        MedicationResponse response = service.createMedication(request);

        assertNotNull(saved.get());
        assertEquals(strength, saved.get().getStrength());
        assertEquals(strength, response.strength());
    }
}
