package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineAnalysis;
import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TimelineServiceImplMutaGate12Test {

    @Test
    void generateMedicationTimeline_includesDosageDataPoints() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 10, 0, 0);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(UUID.randomUUID());
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(LocalDateTime.of(2024, 1, 5, 8, 0));
        dosage.setDosageAmount(new BigDecimal("250.0"));

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndEventTimeBetween")) {
                        return List.of();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return List.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        TimelineServiceImpl service = new TimelineServiceImpl(eventRepo, dosageRepo);

        TimelineAnalysis analysis = service.generateMedicationTimeline(patientId, medicationId, start, end);

        assertNotNull(analysis);
        List<TimelineDataPoint> points = analysis.dataPoints();
        assertEquals(1, points.size());
        TimelineDataPoint point = points.get(0);
        assertEquals("DOSAGE", point.eventType());
        assertEquals("Medication Administration", point.description());
        assertEquals(0, new BigDecimal("250.0").compareTo(point.value()));
        assertEquals("mg", point.unit());
        assertEquals(LocalDateTime.of(2024, 1, 5, 8, 0), point.timestamp());
    }
}
