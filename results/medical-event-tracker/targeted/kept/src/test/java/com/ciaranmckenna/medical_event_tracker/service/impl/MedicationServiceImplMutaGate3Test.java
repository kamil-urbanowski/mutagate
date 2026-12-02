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

class MedicationServiceImplMutaGate3Test {

    @Test
    void createMedicationPersistsAndReturnsGenericName() {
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
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        CreateMedicationRequest request = new CreateMedicationRequest(
                "Panadol",
                "Paracetamol",
                Medication.MedicationType.TABLET,
                new BigDecimal("500.000"),
                "mg",
                "GSK",
                "Pain relief");

        MedicationResponse response = service.createMedication(request);

        assertEquals("Paracetamol", saved.get().getGenericName());
        assertEquals("Paracetamol", response.genericName());
    }
}
