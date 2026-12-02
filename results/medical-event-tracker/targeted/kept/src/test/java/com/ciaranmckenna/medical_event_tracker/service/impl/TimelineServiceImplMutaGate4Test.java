package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineAnalysis;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TimelineServiceImplMutaGate4Test {

    @Test
    void generateMedicationTimeline_buildsDosageDataPointFromDosage() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 0, 0);
        LocalDateTime administeredAt = LocalDateTime.of(2024, 1, 10, 8, 30);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setAdministrationTime(administeredAt);
        dosage.setDosageAmount(new BigDecimal("250.5"));

        MedicalEventRepository eventRepository = (MedicalEventRepository) java.lang.reflect.Proxy.newProxyInstance(
                MedicalEventRepository.class.getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndEventTimeBetween")) {
                        return Collections.emptyList();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicationDosageRepository dosageRepository = (MedicationDosageRepository) java.lang.reflect.Proxy.newProxyInstance(
                MedicationDosageRepository.class.getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return List.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        TimelineServiceImpl service = new TimelineServiceImpl(eventRepository, dosageRepository);

        TimelineAnalysis analysis = service.generateMedicationTimeline(patientId, medicationId, start, end);

        assertNotNull(analysis);
        assertEquals(1, analysis.dataPoints().size());
        var point = analysis.dataPoints().get(0);
        assertNotNull(point);
        assertEquals(administeredAt, point.timestamp());
        assertEquals("DOSAGE", point.eventType());
        assertEquals("Medication Administration", point.description());
        assertEquals(0, new BigDecimal("250.5").compareTo(point.value()));
        assertEquals("mg", point.unit());
        assertNull(point.severity());
        assertNull(point.bmi());
    }
}
