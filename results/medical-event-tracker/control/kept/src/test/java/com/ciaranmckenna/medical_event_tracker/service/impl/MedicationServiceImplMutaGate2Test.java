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
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate2Test {

    @Test
    void createMedicationCopiesAllRequestFieldsToSavedEntityAndMarksItActive() {
        List<String> existsCalls = new ArrayList<>();
        List<Medication> saved = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        switch (method.getName()) {
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return proxy == args[0];
                            default:
                                return "stubRepository";
                        }
                    }
                    switch (method.getName()) {
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            existsCalls.add((String) args[0]);
                            return false;
                        case "save":
                            saved.add((Medication) args[0]);
                            return args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        CreateMedicationRequest request = new CreateMedicationRequest(
                "Panadol",
                "Paracetamol",
                Medication.MedicationType.CAPSULE,
                new BigDecimal("500.250"),
                "mg",
                "GSK",
                "Pain relief");

        MedicationResponse response = service.createMedication(request);

        assertEquals(List.of("Panadol"), existsCalls);
        assertEquals(1, saved.size());

        Medication entity = saved.get(0);
        assertEquals("Panadol", entity.getName());
        assertEquals("Paracetamol", entity.getGenericName());
        assertEquals(Medication.MedicationType.CAPSULE, entity.getType());
        assertEquals(new BigDecimal("500.250"), entity.getStrength());
        assertEquals("mg", entity.getUnit());
        assertEquals("GSK", entity.getManufacturer());
        assertEquals("Pain relief", entity.getDescription());
        assertTrue(entity.isActive());

        assertEquals("Panadol", response.name());
        assertEquals("Paracetamol", response.genericName());
        assertEquals(Medication.MedicationType.CAPSULE, response.type());
        assertEquals(new BigDecimal("500.250"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("GSK", response.manufacturer());
        assertEquals("Pain relief", response.description());
        assertTrue(response.active());
    }
}
