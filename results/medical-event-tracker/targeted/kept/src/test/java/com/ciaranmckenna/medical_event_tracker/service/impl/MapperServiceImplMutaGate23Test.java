package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MapperServiceImplMutaGate23Test {

    @Test
    void mapToEntityForUpdateRequestCopiesCategory() throws Exception {
        InputSanitizer sanitizer = new InputSanitizer() {
            @Override
            public String sanitizeMedicalData(String medicalText) {
                return medicalText;
            }
        };
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        RecordComponent[] components = UpdateMedicalEventRequest.class.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        for (int i = 0; i < components.length; i++) {
            types[i] = components[i].getType();
        }

        Object severity = types[6].getEnumConstants()[0];
        Object category = types[7].getEnumConstants()[0];
        assertNotNull(category);

        Constructor<UpdateMedicalEventRequest> ctor =
                UpdateMedicalEventRequest.class.getDeclaredConstructor(types);
        UpdateMedicalEventRequest request = ctor.newInstance(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 2, 3, 4),
                "Title",
                "Description",
                severity,
                category,
                new BigDecimal("70.5"),
                new BigDecimal("170.0"),
                new BigDecimal("5.0")
        );

        MedicalEvent event = mapper.mapToEntity(request);

        assertSame(category, event.getCategory());
    }
}
