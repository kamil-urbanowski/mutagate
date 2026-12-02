package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate37Test {

    @Test
    void mapToUserProfileResponseReturnsProfileMatchingUser() {
        MapperServiceImpl mapper = new MapperServiceImpl(new InputSanitizer());

        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        UUID id = UUID.randomUUID();
        user.setId(id);

        UserProfileResponse response = mapper.mapToUserProfileResponse(user);

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("jdoe", response.username());
        assertEquals("jdoe@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
    }
}
