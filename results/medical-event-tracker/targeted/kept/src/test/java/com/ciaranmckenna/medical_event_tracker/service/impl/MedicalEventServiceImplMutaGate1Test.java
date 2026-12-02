package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventServiceImplMutaGate1Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void sortDirectionIsAscOnlyForAscAndDescOtherwise() {
        MedicalEventRepository repository = mock(MedicalEventRepository.class);
        MedicalEventServiceImpl service = new MedicalEventServiceImpl(repository);

        Page<MedicalEvent> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(emptyPage);

        UUID patientId = UUID.randomUUID();

        service.getMedicalEventsByPatientIdPaginated(patientId, 0, 10, "title", "asc");
        service.getMedicalEventsByPatientIdPaginated(patientId, 0, 10, "title", "DESC");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());

        List<Pageable> pageables = captor.getAllValues();

        Sort.Order ascOrder = pageables.get(0).getSort().getOrderFor("title");
        Sort.Order descOrder = pageables.get(1).getSort().getOrderFor("title");

        assertThat(ascOrder).isNotNull();
        assertThat(descOrder).isNotNull();
        assertThat(ascOrder.getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(descOrder.getDirection()).isEqualTo(Sort.Direction.DESC);
    }
}
