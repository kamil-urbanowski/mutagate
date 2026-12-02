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

class DashboardServiceImplMutaGate7Test {

    @Test
    void getRecentEventsCountUsesCutoffDaysBackAndReturnsRepositoryCount() {
        AtomicReference<UUID> capturedPatientId = new AtomicReference<>();
        AtomicReference<LocalDateTime> capturedCutoff = new AtomicReference<>();
        AtomicReference<Integer> callCount = new AtomicReference<>(0);

        MedicalEventRepository repository = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("countByPatientIdAndEventTimeAfter")) {
                        capturedPatientId.set((UUID) args[0]);
                        capturedCutoff.set((LocalDateTime) args[1]);
                        callCount.set(callCount.get() + 1);
                        return 42L;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DashboardServiceImpl service = new DashboardServiceImpl(repository, null);
        UUID patientId = UUID.randomUUID();
        int daysBack = 10;

        LocalDateTime before = LocalDateTime.now();
        long result = service.getRecentEventsCount(patientId, daysBack);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(42L, result);
        assertEquals(1, callCount.get());
        assertEquals(patientId, capturedPatientId.get());
        assertNotNull(capturedCutoff.get());

        LocalDateTime lowerBound = before.minusDays(daysBack);
        LocalDateTime upperBound = after.minusDays(daysBack);
        assertFalse(capturedCutoff.get().isBefore(lowerBound),
                "cutoff must not be earlier than now - daysBack");
        assertFalse(capturedCutoff.get().isAfter(upperBound),
                "cutoff must not be later than now - daysBack");
    }
}
