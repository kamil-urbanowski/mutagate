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

class MedicationControllerMutaGate2Test {

    private static class StubMedicationService implements MedicationService {
        private final MedicationResponse toReturn;

        StubMedicationService(MedicationResponse toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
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
    void createMedicationReturnsCreatedResponseWithBody() {
        MedicationResponse expected = new MedicationResponse(
                UUID.randomUUID(),
                "Aspirin",
                "Acetylsalicylic acid",
                Medication.MedicationType.TABLET,
                new BigDecimal("100.000"),
                "mg",
                "Bayer",
                "Pain relief",
                true,
                LocalDateTime.now(),
                LocalDateTime.now());

        MedicationController controller = new MedicationController(new StubMedicationService(expected));

        CreateMedicationRequest request = new CreateMedicationRequest(
                "Aspirin",
                "Acetylsalicylic acid",
                Medication.MedicationType.TABLET,
                new BigDecimal("100.000"),
                "mg",
                "Bayer",
                "Pain relief");

        ResponseEntity<MedicationResponse> result = controller.createMedication(request);

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(expected, result.getBody());
    }
}
