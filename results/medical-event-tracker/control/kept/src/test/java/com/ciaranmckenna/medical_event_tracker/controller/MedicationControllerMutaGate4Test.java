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
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationControllerMutaGate4Test {

    private static class RecordingService implements MedicationService {
        final List<UUID> deleted = new ArrayList<>();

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
            deleted.add(id);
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
            throw new UnsupportedOperationException();
        }
    }

    @Test
    void deleteMedicationDelegatesToServiceAndReturnsNoContent() {
        RecordingService service = new RecordingService();
        MedicationController controller = new MedicationController(service);
        UUID id = UUID.randomUUID();

        ResponseEntity<Void> response = controller.deleteMedication(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        assertEquals(1, service.deleted.size());
        assertEquals(id, service.deleted.get(0));
    }
}
