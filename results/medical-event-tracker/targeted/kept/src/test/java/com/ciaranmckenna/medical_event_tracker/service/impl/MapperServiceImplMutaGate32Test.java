package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate32Test {

    @Test
    void mapToEntityForUpdateRequestCopiesSchedule() throws Exception {
        InputSanitizer sanitizer = new InputSanitizer() {
            @Override
            public String sanitizePatientNotes(String notes, int maxLength) {
                return notes;
            }
        };
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        RecordComponent[] components = UpdateMedicationDosageRequest.class.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        for (int i = 0; i < components.length; i++) {
            types[i] = components[i].getType();
        }
        Object scheduleValue = components[6].getType().getEnumConstants()[0];
        assertNotNull(scheduleValue);

        Constructor<UpdateMedicationDosageRequest> ctor =
                UpdateMedicationDosageRequest.class.getDeclaredConstructor(types);
        UpdateMedicationDosageRequest request = ctor.newInstance(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 2, 3, 4),
                new BigDecimal("2.5"),
                "mg",
                scheduleValue,
                true,
                "some notes"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        Object actualSchedule = result.getSchedule();
        assertEquals(scheduleValue, actualSchedule);
    }
}
