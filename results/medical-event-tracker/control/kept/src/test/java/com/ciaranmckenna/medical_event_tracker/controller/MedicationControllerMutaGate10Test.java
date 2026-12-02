package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.service.MedicationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationControllerMutaGate10Test {

    private static class StubService implements MedicationService {
        private final MedicationResponse response;
        private final String label;
        UUID receivedId;
        int calls;

        StubService(String label, MedicationResponse response) {
            this.label = label;
            this.response = response;
        }

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
            throw new UnsupportedOperationException(label);
        }

        @Override
        public List<MedicationResponse> getAllActiveMedications() {
            throw new UnsupportedOperationException(label);
        }

        @Override
        public MedicationResponse getMedicationById(UUID id) {
            calls++;
            receivedId = id;
            return response;
        }

        @Override
        public MedicationResponse updateMedication(UUID id, UpdateMedicationRequest request) {
            throw new UnsupportedOperationException(label);
        }

        @Override
        public void deleteMedication(UUID id) {
            throw new UnsupportedOperationException(label);
        }

        @Override
        public List<MedicationResponse> searchMedications(String searchTerm) {
            throw new UnsupportedOperationException(label);
        }

        @Override
        public List<MedicationResponse> getMedicationsByType(Medication.MedicationType type) {
            throw new UnsupportedOperationException(label);
        }

        @Override
        public List<MedicationResponse> getMostCommonlyUsedMedications() {
            throw new UnsupportedOperationException(label);
        }

        @Override
        public boolean medicationExistsByName(String name) {
            throw new UnsupportedOperationException(label);
        }
    }

    private static MedicationResponse responseFor(UUID id, String name) {
        return new MedicationResponse(id, name, null, Medication.MedicationType.TABLET,
                null, null, null, null, true, null, null);
    }

    @Test
    void constructorWiresGivenServiceAsDelegate() {
        UUID idA = UUID.randomUUID();
        UUID idB = UUID.randomUUID();
        StubService serviceA = new StubService("A", responseFor(idA, "Aspirin"));
        StubService serviceB = new StubService("B", responseFor(idB, "Ibuprofen"));

        MedicationController controllerA = new MedicationController(serviceA);
        MedicationController controllerB = new MedicationController(serviceB);

        ResponseEntity<MedicationResponse> resultA = controllerA.getMedicationById(idA);
        ResponseEntity<MedicationResponse> resultB = controllerB.getMedicationById(idB);

        assertEquals(HttpStatus.OK, resultA.getStatusCode());
        assertSame(serviceA.response, resultA.getBody());
        assertEquals(idA, serviceA.receivedId);
        assertEquals(1, serviceA.calls);

        assertEquals(HttpStatus.OK, resultB.getStatusCode());
        assertSame(serviceB.response, resultB.getBody());
        assertEquals(idB, serviceB.receivedId);
        assertEquals(1, serviceB.calls);
    }
}
