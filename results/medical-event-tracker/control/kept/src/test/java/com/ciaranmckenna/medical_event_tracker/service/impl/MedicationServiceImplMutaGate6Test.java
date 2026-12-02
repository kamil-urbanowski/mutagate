package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.exception.MedicationNotFoundException;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate6Test {

    @Test
    void getMedicationByIdMapsFoundMedicationAndThrowsWithIdWhenMissing() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setGenericName("Acetylsalicylic acid");
        medication.setStrength(new BigDecimal("75.500"));
        medication.setUnit("mg");
        medication.setManufacturer("Bayer");
        medication.setDescription("Pain relief");
        medication.setActive(true);

        UUID foundId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        List<Object> queriedIds = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByIdAndActiveTrue")) {
                        queriedIds.add(args[0]);
                        if (foundId.equals(args[0])) {
                            return Optional.of(medication);
                        }
                        return Optional.empty();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        MedicationResponse response = service.getMedicationById(foundId);

        assertEquals("Aspirin", response.name());
        assertEquals("Acetylsalicylic acid", response.genericName());
        assertEquals(Medication.MedicationType.TABLET, response.type());
        assertEquals(new BigDecimal("75.500"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("Bayer", response.manufacturer());
        assertEquals("Pain relief", response.description());
        assertTrue(response.active());

        MedicationNotFoundException ex = assertThrows(MedicationNotFoundException.class,
                () -> service.getMedicationById(missingId));
        assertEquals("Medication not found with ID: " + missingId, ex.getMessage());

        assertEquals(List.of(foundId, missingId), queriedIds);
    }
}
