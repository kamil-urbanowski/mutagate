package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardServiceImplMutaGate7Test {

    @Test
    void getEventsBySeverityReturnsCountsFromRepository() {
        UUID patientId = UUID.randomUUID();

        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{MedicalEventSeverity.MILD, 3L});
        rows.add(new Object[]{MedicalEventSeverity.CRITICAL, 5L});

        MedicalEventRepository eventRepository = (MedicalEventRepository) Proxy.newProxyInstance(
                MedicalEventRepository.class.getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("countByPatientIdGroupBySeverity")) {
                        return rows;
                    }
                    return null;
                });

        DashboardServiceImpl service = new DashboardServiceImpl(eventRepository, null);

        Map<MedicalEventSeverity, Long> result = service.getEventsBySeverity(patientId);

        assertEquals(2, result.size());
        assertEquals(3L, result.get(MedicalEventSeverity.MILD));
        assertEquals(5L, result.get(MedicalEventSeverity.CRITICAL));
    }
}
