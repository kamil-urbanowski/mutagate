package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate7Test {

    @Test
    @SuppressWarnings("unchecked")
    void createEventProperties_ReturnsMapPopulatedWithEventFields() throws Exception {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        UUID id = UUID.randomUUID();
        MedicalEvent event = new MedicalEvent();
        event.setId(id);
        event.setDescription("Some description");
        event.setCategory(MedicalEventCategory.SYMPTOM);
        event.setSeverity(MedicalEventSeverity.SEVERE);

        Method method = TimelineServiceImpl.class.getDeclaredMethod("createEventProperties", MedicalEvent.class);
        method.setAccessible(true);

        Map<String, Object> result = (Map<String, Object>) method.invoke(service, event);

        assertEquals(4, result.size());
        assertEquals(id, result.get("eventId"));
        assertEquals("Some description", result.get("description"));
        assertEquals(MedicalEventCategory.SYMPTOM, result.get("category"));
        assertEquals(MedicalEventSeverity.SEVERE, result.get("severity"));
    }
}
