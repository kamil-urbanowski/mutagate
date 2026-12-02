package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DashboardServiceImplMutaGate8Test {

    @Test
    void getRecentEventsCountReturnsRepositoryCountUsingCutoffFromDaysBack() {
        AtomicReference<UUID> capturedPatient = new AtomicReference<>();
        AtomicReference<LocalDateTime> capturedCutoff = new AtomicReference<>();

        MedicalEventRepository repository = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("countByPatientIdAndEventTimeAfter")) {
                        capturedPatient.set((UUID) args[0]);
                        capturedCutoff.set((LocalDateTime) args[1]);
                        return 42L;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DashboardServiceImpl service = new DashboardServiceImpl(repository, null);
        UUID patientId = UUID.randomUUID();

        LocalDateTime before = LocalDateTime.now();
        long result = service.getRecentEventsCount(patientId, 3);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(42L, result);
        assertEquals(patientId, capturedPatient.get());
        LocalDateTime cutoff = capturedCutoff.get();
        assertNotNull(cutoff);
        assertFalse(cutoff.isBefore(before.minusDays(3)));
        assertFalse(cutoff.isAfter(after.minusDays(3)));
    }
}
