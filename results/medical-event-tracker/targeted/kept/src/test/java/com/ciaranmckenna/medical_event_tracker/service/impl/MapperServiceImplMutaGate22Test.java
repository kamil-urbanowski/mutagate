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

class MapperServiceImplMutaGate22Test {

    @Test
    void mapToEntityForUpdateRequestCopiesSeverity() throws Exception {
        InputSanitizer sanitizer = new InputSanitizer() {
            @Override
            public String sanitizeMedicalData(String medicalText) {
                return medicalText;
            }
        };
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        RecordComponent[] components = UpdateMedicalEventRequest.class.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        Object[] args = new Object[components.length];
        Object expectedSeverity = null;

        for (int i = 0; i < components.length; i++) {
            RecordComponent c = components[i];
            Class<?> type = c.getType();
            types[i] = type;
            Object value;
            if (type == UUID.class) {
                value = UUID.randomUUID();
            } else if (type == LocalDateTime.class) {
                value = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
            } else if (type == String.class) {
                value = "text";
            } else if (type == BigDecimal.class) {
                value = new BigDecimal("1.5");
            } else if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                value = constants[constants.length - 1];
                if (c.getName().equals("severity")) {
                    expectedSeverity = value;
                }
            } else {
                value = null;
            }
            args[i] = value;
        }

        assertNotNull(expectedSeverity);

        Constructor<UpdateMedicalEventRequest> ctor =
                UpdateMedicalEventRequest.class.getDeclaredConstructor(types);
        UpdateMedicalEventRequest request = ctor.newInstance(args);

        MedicalEvent event = mapper.mapToEntity(request);

        assertSame(expectedSeverity, event.getSeverity());
    }
}
