package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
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

class DashboardServiceImplMutaGate4Test {

    @Test
    void getEventsBySeverityMapsEachRowAndForwardsPatientId() {
        List<Object[]> rows = new ArrayList<>();
        List<Object> receivedArgs = new ArrayList<>();
        List<String> calledMethods = new ArrayList<>();

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    calledMethods.add(method.getName());
                    if (method.getName().equals("countByPatientIdGroupBySeverity")) {
                        receivedArgs.add(args[0]);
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
        UUID patientId = UUID.randomUUID();

        rows.add(new Object[]{MedicalEventSeverity.MILD, 5L});
        rows.add(new Object[]{MedicalEventSeverity.SEVERE, 2L});
        rows.add(new Object[]{MedicalEventSeverity.CRITICAL, 1L});

        Map<MedicalEventSeverity, Long> result = service.getEventsBySeverity(patientId);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(5L, result.get(MedicalEventSeverity.MILD));
        assertEquals(2L, result.get(MedicalEventSeverity.SEVERE));
        assertEquals(1L, result.get(MedicalEventSeverity.CRITICAL));
        assertFalse(result.containsKey(MedicalEventSeverity.MODERATE));
        assertEquals(1, receivedArgs.size());
        assertEquals(patientId, receivedArgs.get(0));
        assertEquals(List.of("countByPatientIdGroupBySeverity"), calledMethods);

        rows.clear();
        Map<MedicalEventSeverity, Long> empty = service.getEventsBySeverity(patientId);
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
    }
}
