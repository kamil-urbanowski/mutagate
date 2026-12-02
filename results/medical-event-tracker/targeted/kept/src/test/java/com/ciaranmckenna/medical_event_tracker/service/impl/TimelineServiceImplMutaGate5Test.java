package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TimelineServiceImplMutaGate5Test {

    @Test
    @SuppressWarnings("unchecked")
    void createDosageProperties_ReturnsMapPopulatedFromDosage() throws Exception {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        UUID dosageId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("250.0");

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(dosageId);
        dosage.setPatientId(UUID.randomUUID());
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(LocalDateTime.now());
        dosage.setDosageAmount(amount);

        Method method = TimelineServiceImpl.class.getDeclaredMethod(
                "createDosageProperties", MedicationDosage.class);
        method.setAccessible(true);

        Map<String, Object> properties = (Map<String, Object>) method.invoke(service, dosage);

        assertThat(properties).isNotNull();
        assertThat(properties).hasSize(4);
        assertThat(properties).containsEntry("dosageId", dosageId);
        assertThat(properties).containsEntry("medicationId", medicationId);
        assertThat(properties).containsEntry("amount", amount);
        assertThat(properties).containsKey("schedule");
    }
}
