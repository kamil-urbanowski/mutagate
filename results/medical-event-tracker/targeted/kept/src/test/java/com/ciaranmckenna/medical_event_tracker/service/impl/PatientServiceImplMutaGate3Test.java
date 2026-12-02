package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.PatientMedicationRepository;
import com.ciaranmckenna.medical_event_tracker.repository.PatientRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class PatientServiceImplMutaGate3Test {

    @Test
    void findPatientsByAgeRange_boundaryValuesAreAcceptedAndInvalidOnesRejected() {
        PatientRepository patientRepository = mock(PatientRepository.class);
        PatientMedicationRepository patientMedicationRepository = mock(PatientMedicationRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(patientRepository, patientMedicationRepository);

        User user = new User();
        user.setId(UUID.randomUUID());

        // minAge == 0 and maxAge == 0 are valid (kills "<" -> "<=" on both negatives checks)
        List<PatientResponse> zeroZero = service.findPatientsByAgeRange(0, 0, user);
        assertTrue(zeroZero.isEmpty());

        // minAge == maxAge is valid (kills ">" -> ">=")
        List<PatientResponse> equal = service.findPatientsByAgeRange(30, 30, user);
        assertEquals(0, equal.size());

        // Genuinely invalid ranges are still rejected
        assertThrows(IllegalArgumentException.class, () -> service.findPatientsByAgeRange(-1, 5, user));
        assertThrows(IllegalArgumentException.class, () -> service.findPatientsByAgeRange(0, -1, user));
        assertThrows(IllegalArgumentException.class, () -> service.findPatientsByAgeRange(31, 30, user));
    }
}
