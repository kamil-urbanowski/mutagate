package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplMutaGate7Test {

    @Test
    void getMedicationsByTypeForwardsTypeAndMapsEveryMedicationInOrder() {
        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        first.setGenericName("Acetylsalicylic acid");
        first.setStrength(new BigDecimal("75.500"));
        first.setUnit("mg");
        first.setManufacturer("Bayer");
        first.setDescription("Pain relief");
        first.setActive(true);

        Medication second = new Medication("Ibuprofen", Medication.MedicationType.TABLET);
        second.setStrength(new BigDecimal("200"));
        second.setUnit("mg");
        second.setActive(true);

        List<Medication> stored = List.of(first, second);
        List<Object> receivedTypes = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByTypeAndActiveTrue")) {
                        receivedTypes.add(args[0]);
                        return stored;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        List<MedicationResponse> result = service.getMedicationsByType(Medication.MedicationType.TABLET);

        assertEquals(List.of(Medication.MedicationType.TABLET), receivedTypes);
        assertEquals(2, result.size());

        MedicationResponse r1 = result.get(0);
        assertEquals("Aspirin", r1.name());
        assertEquals("Acetylsalicylic acid", r1.genericName());
        assertEquals(Medication.MedicationType.TABLET, r1.type());
        assertEquals(new BigDecimal("75.500"), r1.strength());
        assertEquals("mg", r1.unit());
        assertEquals("Bayer", r1.manufacturer());
        assertEquals("Pain relief", r1.description());
        assertTrue(r1.active());

        MedicationResponse r2 = result.get(1);
        assertEquals("Ibuprofen", r2.name());
        assertEquals(new BigDecimal("200"), r2.strength());
        assertEquals("mg", r2.unit());

        assertThrows(UnsupportedOperationException.class, () -> result.add(r1));
    }
}
