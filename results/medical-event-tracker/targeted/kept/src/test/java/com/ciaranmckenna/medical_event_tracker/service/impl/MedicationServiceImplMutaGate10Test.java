package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate10Test {

    @Test
    void createMedicationReturnsResponseMappedFromSavedMedication() {
        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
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

        CreateMedicationRequest request = new CreateMedicationRequest(
                "Aspirin",
                "Acetylsalicylic acid",
                Medication.MedicationType.TABLET,
                new BigDecimal("100.500"),
                "mg",
                "Bayer",
                "Pain relief");

        MedicationResponse response = service.createMedication(request);

        assertNotNull(response);
        assertEquals("Aspirin", response.name());
        assertEquals("Acetylsalicylic acid", response.genericName());
        assertEquals(Medication.MedicationType.TABLET, response.type());
        assertEquals(new BigDecimal("100.500"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("Bayer", response.manufacturer());
        assertEquals("Pain relief", response.description());
        assertTrue(response.active());
    }
}
