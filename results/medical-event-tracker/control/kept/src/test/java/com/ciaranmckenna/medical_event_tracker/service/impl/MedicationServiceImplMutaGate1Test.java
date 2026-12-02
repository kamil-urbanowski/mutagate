package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationServiceImplMutaGate1Test {

    @Test
    void partialUpdateChangesOnlyProvidedFieldsAndSkipsDuplicateCheckForCaseOnlyRename() {
        UUID id = UUID.randomUUID();

        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setGenericName("Acetylsalicylic acid");
        medication.setStrength(new BigDecimal("100.000"));
        medication.setUnit("mg");
        medication.setManufacturer("OldCo");
        medication.setDescription("Pain relief");

        AtomicInteger existsCalls = new AtomicInteger();
        List<Medication> saved = new ArrayList<>();

        MedicationRepository repository = (MedicationRepository) Proxy.newProxyInstance(
                MedicationRepository.class.getClassLoader(),
                new Class<?>[]{MedicationRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findByIdAndActiveTrue":
                            return id.equals(args[0]) ? Optional.of(medication) : Optional.empty();
                        case "existsByNameIgnoreCaseAndActiveTrue":
                            existsCalls.incrementAndGet();
                            return Boolean.TRUE;
                        case "save":
                            saved.add((Medication) args[0]);
                            return args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "MedicationRepositoryStub";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicationServiceImpl service = new MedicationServiceImpl(repository);

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                "ASPIRIN", null, null, new BigDecimal("250.000"), null, "NewCo", null);

        MedicationResponse response = service.updateMedication(id, request);

        assertEquals(0, existsCalls.get());
        assertEquals(1, saved.size());
        assertSame(medication, saved.get(0));

        assertEquals("ASPIRIN", response.name());
        assertEquals("Acetylsalicylic acid", response.genericName());
        assertEquals(Medication.MedicationType.TABLET, response.type());
        assertEquals(new BigDecimal("250.000"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("NewCo", response.manufacturer());
        assertEquals("Pain relief", response.description());
    }
}
