package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationServiceImplMutaGate13Test {

    @Test
    void getMedicationByIdReturnsMappedResponse() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setGenericName("Acetylsalicylic acid");
        medication.setStrength(new BigDecimal("100.500"));
        medication.setUnit("mg");
        medication.setManufacturer("Bayer");
        medication.setDescription("Pain relief");

        UUID requestedId = UUID.randomUUID();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByIdAndActiveTrue")) {
                        assertEquals(requestedId, args[0]);
                        return Optional.of(medication);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        MedicationResponse response = service.getMedicationById(requestedId);

        assertNotNull(response);
        assertEquals("Aspirin", response.name());
        assertEquals("Acetylsalicylic acid", response.genericName());
        assertEquals(Medication.MedicationType.TABLET, response.type());
        assertEquals(new BigDecimal("100.500"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("Bayer", response.manufacturer());
        assertEquals("Pain relief", response.description());
    }
}
