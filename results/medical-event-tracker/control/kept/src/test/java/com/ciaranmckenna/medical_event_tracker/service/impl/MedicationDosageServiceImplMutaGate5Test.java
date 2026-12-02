package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageServiceImplMutaGate5Test {

    private static class Recorder implements InvocationHandler {
        final List<String> calledMethods = new ArrayList<>();
        Object[] lastArgs;
        final List<MedicationDosage> toReturn = new ArrayList<>();

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
            calledMethods.add(method.getName());
            lastArgs = args;
            if (method.getName().equals("findByPatientIdAndAdministrationTimeBetween")) {
                return toReturn;
            }
            if (method.getName().equals("toString")) {
                return "recorder";
            }
            if (method.getName().equals("hashCode")) {
                return 1;
            }
            if (method.getName().equals("equals")) {
                return proxy == args[0];
            }
            return null;
        }
    }

    @Test
    void getMedicationDosagesByPatientIdAndDateRange_delegatesWithExactArgumentsAndReturnsSameList() {
        Recorder recorder = new Recorder();
        MedicationDosageRepository repo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                recorder);

        UUID patientId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 10, 8, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 20, 18, 30);

        MedicationDosage d = new MedicationDosage(patientId, UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 15, 9, 0), new BigDecimal("5"), "mg", DosageSchedule.PM);
        recorder.toReturn.add(d);

        MedicationDosageServiceImpl service = new MedicationDosageServiceImpl(repo);

        List<MedicationDosage> result = service.getMedicationDosagesByPatientIdAndDateRange(patientId, start, end);

        assertSame(recorder.toReturn, result);
        assertEquals(1, recorder.calledMethods.size());
        assertEquals("findByPatientIdAndAdministrationTimeBetween", recorder.calledMethods.get(0));
        assertEquals(3, recorder.lastArgs.length);
        assertSame(patientId, recorder.lastArgs[0]);
        assertSame(start, recorder.lastArgs[1]);
        assertSame(end, recorder.lastArgs[2]);
        assertTrue(result.contains(d));
    }
}
