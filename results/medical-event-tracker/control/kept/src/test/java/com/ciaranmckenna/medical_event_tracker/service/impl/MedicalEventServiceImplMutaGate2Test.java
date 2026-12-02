package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventResponse;
import com.ciaranmckenna.medical_event_tracker.dto.PagedMedicalEventResponse;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

class MedicalEventServiceImplMutaGate2Test {

    @Test
    void getMedicalEventsByPatientIdPaginated_mapsAllFieldsAndNormalizesSort() {
        MedicalEventRepository repository = Mockito.mock(MedicalEventRepository.class);
        MedicalEventServiceImpl service = new MedicalEventServiceImpl(repository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2024, 5, 6, 7, 8);
        LocalDateTime createdAt = LocalDateTime.of(2024, 5, 6, 9, 10);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 5, 7, 11, 12);

        MedicalEvent event = new MedicalEvent();
        event.setId(eventId);
        event.setPatientId(patientId);
        event.setMedicationId(medicationId);
        event.setEventTime(eventTime);
        event.setTitle("Rash");
        event.setDescription("Red rash on arm");
        event.setSeverity(MedicalEventSeverity.CRITICAL);
        event.setCategory(MedicalEventCategory.ADVERSE_REACTION);
        event.setWeightKg(new BigDecimal("70.5"));
        event.setHeightCm(new BigDecimal("175.2"));
        event.setDosageGiven(new BigDecimal("2.5"));
        event.setCreatedAt(createdAt);
        event.setUpdatedAt(updatedAt);

        Mockito.when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(event), PageRequest.of(2, 5), 11));

        PagedMedicalEventResponse response =
                service.getMedicalEventsByPatientIdPaginated(patientId, 2, 5, "created_at", "asc");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(repository).findAll(any(Specification.class), captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("createdAt")).isNotNull();
        assertThat(pageable.getSort().getOrderFor("createdAt").getDirection())
                .isEqualTo(Sort.Direction.ASC);

        assertThat(response.content()).hasSize(1);
        MedicalEventResponse dto = response.content().get(0);
        assertThat(dto.id()).isEqualTo(eventId);
        assertThat(dto.patientId()).isEqualTo(patientId);
        assertThat(dto.medicationId()).isEqualTo(medicationId);
        assertThat(dto.eventTime()).isEqualTo(eventTime);
        assertThat(dto.title()).isEqualTo("Rash");
        assertThat(dto.description()).isEqualTo("Red rash on arm");
        assertThat(dto.severity()).isEqualTo(MedicalEventSeverity.CRITICAL);
        assertThat(dto.category()).isEqualTo(MedicalEventCategory.ADVERSE_REACTION);
        assertThat(dto.weightKg()).isEqualTo(new BigDecimal("70.5"));
        assertThat(dto.heightCm()).isEqualTo(new BigDecimal("175.2"));
        assertThat(dto.dosageGiven()).isEqualTo(new BigDecimal("2.5"));
        assertThat(dto.createdAt()).isEqualTo(createdAt);
        assertThat(dto.updatedAt()).isEqualTo(updatedAt);

        assertThat(response.page()).isEqualTo(2);
        assertThat(response.size()).isEqualTo(5);
        assertThat(response.totalElements()).isEqualTo(11);
        assertThat(response.sortBy()).isEqualTo("created_at");
        assertThat(response.sortDirection()).isEqualTo("asc");
    }
}
