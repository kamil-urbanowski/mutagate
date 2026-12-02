package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationServiceImplMutaGate14Test {

    @Test
    void getMedicationsByTypeReturnsMappedMedications() {
        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.TABLET);
        List<Medication> stored = List.of(first, second);

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByTypeAndActiveTrue")
                            && args[0] == Medication.MedicationType.TABLET) {
                        return stored;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        List<MedicationResponse> result = service.getMedicationsByType(Medication.MedicationType.TABLET);

        assertEquals(2, result.size());
        assertEquals("Aspirin", result.get(0).name());
        assertEquals("Ibuprofen", result.get(1).name());
        assertEquals(Medication.MedicationType.TABLET, result.get(0).type());
    }
}
