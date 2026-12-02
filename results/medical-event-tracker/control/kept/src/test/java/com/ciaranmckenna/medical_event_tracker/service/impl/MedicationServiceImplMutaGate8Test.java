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

class MedicationServiceImplMutaGate8Test {

    @Test
    void getMostCommonlyUsedMedications_mapsRepositoryResultsInOrderAndOnlyCallsFindMostCommonlyUsed() {
        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        first.setGenericName("Acetylsalicylic acid");
        first.setStrength(new BigDecimal("75.500"));
        first.setUnit("mg");
        first.setManufacturer("Bayer");
        first.setDescription("Pain relief");
        first.setActive(true);

        Medication second = new Medication("Ventolin", Medication.MedicationType.INHALER);
        second.setGenericName("Salbutamol");
        second.setStrength(new BigDecimal("100"));
        second.setUnit("mcg");
        second.setManufacturer("GSK");
        second.setDescription("Reliever");
        second.setActive(true);

        List<String> calls = new ArrayList<>();
        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    calls.add(method.getName());
                    if (method.getName().equals("findMostCommonlyUsed")) {
                        return List.of(first, second);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        List<MedicationResponse> result = service.getMostCommonlyUsedMedications();

        assertEquals(List.of("findMostCommonlyUsed"), calls);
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
        assertEquals("Ventolin", r2.name());
        assertEquals("Salbutamol", r2.genericName());
        assertEquals(Medication.MedicationType.INHALER, r2.type());
        assertEquals(new BigDecimal("100"), r2.strength());
        assertEquals("mcg", r2.unit());
        assertEquals("GSK", r2.manufacturer());
        assertEquals("Reliever", r2.description());
        assertTrue(r2.active());

        assertThrows(UnsupportedOperationException.class, () -> result.add(r1));
    }
}
