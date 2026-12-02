package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardServiceImplMutaGate3Test {

    @Test
    void getEventsByCategoryMapsRowsToCountsAndPassesPatientId() {
        UUID patientId = UUID.randomUUID();
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{MedicalEventCategory.SYMPTOM, 5L});
        rows.add(new Object[]{MedicalEventCategory.EMERGENCY, 2L});
        rows.add(new Object[]{MedicalEventCategory.TEST, 11L});

        List<UUID> receivedIds = new ArrayList<>();
        List<String> calledMethods = new ArrayList<>();

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    calledMethods.add(method.getName());
                    if (method.getName().equals("countByPatientIdGroupByCategory")) {
                        receivedIds.add((UUID) args[0]);
                        return rows;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException(method.getName());
                });

        DashboardServiceImpl service = new DashboardServiceImpl(eventRepo, dosageRepo);

        Map<MedicalEventCategory, Long> result = service.getEventsByCategory(patientId);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(5L, result.get(MedicalEventCategory.SYMPTOM));
        assertEquals(2L, result.get(MedicalEventCategory.EMERGENCY));
        assertEquals(11L, result.get(MedicalEventCategory.TEST));
        assertFalse(result.containsKey(MedicalEventCategory.MEDICATION));
        assertEquals(List.of(patientId), receivedIds);
        assertEquals(List.of("countByPatientIdGroupByCategory"), calledMethods);

        // Empty repository result yields an empty map
        rows.clear();
        Map<MedicalEventCategory, Long> empty = service.getEventsByCategory(patientId);
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
    }
}
