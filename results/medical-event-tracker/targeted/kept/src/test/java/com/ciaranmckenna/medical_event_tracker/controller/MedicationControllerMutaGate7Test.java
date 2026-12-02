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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationControllerMutaGate7Test {

    private static class StubService implements MedicationService {
        private final List<MedicationResponse> result;
        Medication.MedicationType receivedType;

        StubService(List<MedicationResponse> result) {
            this.result = result;
        }

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
            return null;
        }

        @Override
        public List<MedicationResponse> getAllActiveMedications() {
            return null;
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
            return null;
        }

        @Override
        public List<MedicationResponse> getMedicationsByType(Medication.MedicationType type) {
            this.receivedType = type;
            return result;
        }

        @Override
        public List<MedicationResponse> getMostCommonlyUsedMedications() {
            return null;
        }

        @Override
        public boolean medicationExistsByName(String name) {
            return false;
        }
    }

    @Test
    void getMedicationsByTypeReturnsOkResponseWithServiceResults() {
        MedicationResponse med = new MedicationResponse(
                UUID.randomUUID(), "Aspirin", "Acetylsalicylic acid",
                Medication.MedicationType.TABLET, new BigDecimal("100"), "mg",
                "Acme", "Pain relief", true,
                LocalDateTime.of(2024, 1, 1, 10, 0), LocalDateTime.of(2024, 1, 2, 10, 0));
        List<MedicationResponse> expected = List.of(med);
        StubService service = new StubService(expected);
        MedicationController controller = new MedicationController(service);

        ResponseEntity<List<MedicationResponse>> response =
                controller.getMedicationsByType(Medication.MedicationType.TABLET);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        assertEquals(Medication.MedicationType.TABLET, service.receivedType);
    }
}
