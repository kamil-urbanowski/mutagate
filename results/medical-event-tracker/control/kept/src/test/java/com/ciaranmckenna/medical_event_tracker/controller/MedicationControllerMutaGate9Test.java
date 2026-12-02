package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.service.MedicationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationControllerMutaGate9Test {

    private static class StubMedicationService implements MedicationService {
        final List<String> receivedNames = new ArrayList<>();

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> getAllActiveMedications() {
            throw new UnsupportedOperationException();
        }

        @Override
        public MedicationResponse getMedicationById(UUID id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MedicationResponse updateMedication(UUID id, UpdateMedicationRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void deleteMedication(UUID id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> searchMedications(String searchTerm) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> getMedicationsByType(Medication.MedicationType type) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> getMostCommonlyUsedMedications() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean medicationExistsByName(String name) {
            receivedNames.add(name);
            return "Aspirin".equals(name);
        }
    }

    @Test
    void checkMedicationExistsDelegatesNameAndReturnsServiceResultWithOkStatus() {
        StubMedicationService service = new StubMedicationService();
        MedicationController controller = new MedicationController(service);

        ResponseEntity<Boolean> found = controller.checkMedicationExists("Aspirin");
        ResponseEntity<Boolean> missing = controller.checkMedicationExists("Unknown");

        assertEquals(HttpStatus.OK, found.getStatusCode());
        assertNotNull(found.getBody());
        assertEquals(Boolean.TRUE, found.getBody());

        assertEquals(HttpStatus.OK, missing.getStatusCode());
        assertNotNull(missing.getBody());
        assertEquals(Boolean.FALSE, missing.getBody());

        assertEquals(List.of("Aspirin", "Unknown"), service.receivedNames);
    }
}
