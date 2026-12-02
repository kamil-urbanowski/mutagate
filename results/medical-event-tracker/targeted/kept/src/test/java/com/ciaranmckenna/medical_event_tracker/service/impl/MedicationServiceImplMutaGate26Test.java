package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationServiceImplMutaGate26Test {

    @Test
    void searchWithNullOrBlankTermReturnsAllActiveMedications() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        List<Medication> active = List.of(medication);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByActiveTrue":
                            return active;
                        case "toString":
                            return "stubRepository";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        List<MedicationResponse> nullResult = service.searchMedications(null);
        assertEquals(1, nullResult.size());
        assertEquals("Aspirin", nullResult.get(0).name());

        List<MedicationResponse> blankResult = service.searchMedications("   ");
        assertEquals(1, blankResult.size());
        assertEquals("Aspirin", blankResult.get(0).name());
    }
}
