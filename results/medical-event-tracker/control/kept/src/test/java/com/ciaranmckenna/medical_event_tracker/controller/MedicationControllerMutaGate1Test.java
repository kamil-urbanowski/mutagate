package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.service.MedicationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MedicationControllerMutaGate1Test {

    private static class StubService implements MedicationService {
        CreateMedicationRequest received;
        int createCalls = 0;
        MedicationResponse toReturn;
        RuntimeException toThrow;

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
            createCalls++;
            received = request;
            if (toThrow != null) {
                throw toThrow;
            }
            return toReturn;
        }

        @Override
        public List<MedicationResponse> getAllActiveMedications() {
            return List.of();
        }

        @Override
        public MedicationResponse getMedicationById(UUID id) {
            return null;
        }

        @Override
        public MedicationResponse updateMedication(UUID id, UpdateMedicationRequest request) {
            return null;
        }

        @Override
        public void deleteMedication(UUID id) {
        }

        @Override
        public List<MedicationResponse> searchMedications(String searchTerm) {
            return List.of();
        }

        @Override
        public List<MedicationResponse> getMedicationsByType(Medication.MedicationType type) {
            return List.of();
        }

        @Override
        public List<MedicationResponse> getMostCommonlyUsedMedications() {
            return List.of();
        }

        @Override
        public boolean medicationExistsByName(String name) {
            return false;
        }
    }

    @Test
    void createMedicationReturnsCreatedWithServiceResponseAndPropagatesIllegalArgument() {
        StubService service = new StubService();
        MedicationController controller = new MedicationController(service);

        CreateMedicationRequest request = new CreateMedicationRequest(
                "Ibuprofen", "Ibuprofen generic", Medication.MedicationType.TABLET,
                new BigDecimal("200.000"), "mg", "ACME", "Pain relief");
        MedicationResponse expected = new MedicationResponse(
                UUID.randomUUID(), "Ibuprofen", "Ibuprofen generic", Medication.MedicationType.TABLET,
                new BigDecimal("200.000"), "mg", "ACME", "Pain relief", true,
                LocalDateTime.now(), LocalDateTime.now());
        service.toReturn = expected;

        ResponseEntity<MedicationResponse> result = controller.createMedication(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(expected, result.getBody());
        assertSame(request, service.received);
        assertEquals(1, service.createCalls);

        IllegalArgumentException failure = new IllegalArgumentException("duplicate medication");
        service.toThrow = failure;

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> controller.createMedication(request));
        assertSame(failure, thrown);
        assertEquals(2, service.createCalls);
    }
}
