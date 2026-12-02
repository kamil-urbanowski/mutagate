package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardServiceImplMutaGate6Test {

    @Test
    void getEventsByCategoryReturnsCountsFromRepository() {
        UUID patientId = UUID.randomUUID();

        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{MedicalEventCategory.SYMPTOM, 3L});
        rows.add(new Object[]{MedicalEventCategory.EMERGENCY, 5L});

        MedicalEventRepository repository = (MedicalEventRepository) Proxy.newProxyInstance(
                MedicalEventRepository.class.getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("countByPatientIdGroupByCategory")
                            && args != null && patientId.equals(args[0])) {
                        return rows;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DashboardServiceImpl service = new DashboardServiceImpl(repository, null);

        Map<MedicalEventCategory, Long> result = service.getEventsByCategory(patientId);

        assertEquals(2, result.size());
        assertEquals(3L, result.get(MedicalEventCategory.SYMPTOM));
        assertEquals(5L, result.get(MedicalEventCategory.EMERGENCY));
    }
}
