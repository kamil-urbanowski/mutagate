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

class MedicationServiceImplMutaGate4Test {

    @Test
    void createMedicationSetsTypeOnSavedEntityAndResponse() {
        List<Medication> saved = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            return false;
                        case "save":
                            saved.add((Medication) args[0]);
                            return args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "stub";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        CreateMedicationRequest request = new CreateMedicationRequest(
                "Aspirin", "Acetylsalicylic acid", Medication.MedicationType.CAPSULE,
                new BigDecimal("100.000"), "mg", "Bayer", "Pain relief");

        MedicationResponse response = service.createMedication(request);

        assertEquals(1, saved.size());
        assertEquals(Medication.MedicationType.CAPSULE, saved.get(0).getType());
        assertEquals(Medication.MedicationType.CAPSULE, response.type());
    }
}
