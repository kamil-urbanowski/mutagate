package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventResponse;
import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventSearchRequest;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicalEventServiceImplMutaGate1Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void searchMedicalEvents_MapsAllFieldsAndBuildsPageableFromRequest() {
        MedicalEventRepository repository = Mockito.mock(MedicalEventRepository.class);
        MedicalEventServiceImpl service = new MedicalEventServiceImpl(repository);

        UUID eventId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2026, 3, 4, 10, 30);
        LocalDateTime createdAt = LocalDateTime.of(2026, 3, 4, 11, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 3, 5, 12, 0);

        MedicalEvent event = new MedicalEvent();
        event.setId(eventId);
        event.setPatientId(patientId);
        event.setMedicationId(medicationId);
        event.setEventTime(eventTime);
        event.setTitle("Rash");
        event.setDescription("Skin rash on arm");
        event.setSeverity(MedicalEventSeverity.MODERATE);
        event.setCategory(MedicalEventCategory.ADVERSE_REACTION);
        event.setWeightKg(new BigDecimal("70.5"));
        event.setHeightCm(new BigDecimal("175.0"));
        event.setDosageGiven(new BigDecimal("2.5"));
        event.setCreatedAt(createdAt);
        event.setUpdatedAt(updatedAt);

        Mockito.when(repository.findAll(Mockito.any(Specification.class), Mockito.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(event), PageRequest.of(2, 5), 11));

        MedicalEventSearchRequest request = new MedicalEventSearchRequest(
                patientId, null, null, null, null, null, null,
                2, 5, "created_at", "asc");

        PagedMedicalEventResponse response = service.searchMedicalEvents(request);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        ArgumentCaptor<Specification> specCaptor = ArgumentCaptor.forClass(Specification.class);
        Mockito.verify(repository).findAll(specCaptor.capture(), pageableCaptor.capture());

        assertNotNull(specCaptor.getValue());
        Pageable pageable = pageableCaptor.getValue();
        assertEquals(2, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        Sort.Order order = pageable.getSort().getOrderFor("createdAt");
        assertNotNull(order);
        assertEquals(Sort.Direction.ASC, order.getDirection());

        assertEquals(1, response.content().size());
        MedicalEventResponse mapped = response.content().get(0);
        assertEquals(eventId, mapped.id());
        assertEquals(patientId, mapped.patientId());
        assertEquals(medicationId, mapped.medicationId());
        assertEquals(eventTime, mapped.eventTime());
        assertEquals("Rash", mapped.title());
        assertEquals("Skin rash on arm", mapped.description());
        assertEquals(MedicalEventSeverity.MODERATE, mapped.severity());
        assertEquals(MedicalEventCategory.ADVERSE_REACTION, mapped.category());
        assertEquals(new BigDecimal("70.5"), mapped.weightKg());
        assertEquals(new BigDecimal("175.0"), mapped.heightCm());
        assertEquals(new BigDecimal("2.5"), mapped.dosageGiven());
        assertEquals(createdAt, mapped.createdAt());
        assertEquals(updatedAt, mapped.updatedAt());

        assertEquals(2, response.page());
        assertEquals(5, response.size());
        assertEquals(11L, response.totalElements());
        assertEquals("created_at", response.sortBy());
        assertEquals("asc", response.sortDirection());
    }
}
