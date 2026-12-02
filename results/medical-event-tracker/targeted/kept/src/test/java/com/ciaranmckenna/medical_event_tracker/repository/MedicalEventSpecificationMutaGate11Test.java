package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate11Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void medicationFilterAppliedOnlyWhenIdsPresentAndNonEmpty() {
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        // Case 1: non-empty list -> filter applied
        Root<MedicalEvent> root1 = mock(Root.class);
        CriteriaQuery<?> query1 = mock(CriteriaQuery.class);
        CriteriaBuilder cb1 = mock(CriteriaBuilder.class);
        Path<Object> path1 = mock(Path.class);
        Predicate inPredicate = mock(Predicate.class);
        when(root1.<Object>get("medicationId")).thenReturn(path1);
        when(path1.in((Collection<?>) ids)).thenReturn(inPredicate);

        MedicalEventSearchRequest withIds = new MedicalEventSearchRequest(
                null, null, null, null, ids, null, null, 0, 10, "eventTime", "DESC");
        Specification<MedicalEvent> spec1 = MedicalEventSpecification.createSpecification(withIds);
        spec1.toPredicate(root1, query1, cb1);

        verify(root1).get("medicationId");
        verify(path1).in((Collection<?>) ids);

        // Case 2: null list -> filter not applied
        Root<MedicalEvent> root2 = mock(Root.class);
        CriteriaQuery<?> query2 = mock(CriteriaQuery.class);
        CriteriaBuilder cb2 = mock(CriteriaBuilder.class);
        MedicalEventSearchRequest nullIds = new MedicalEventSearchRequest(
                null, null, null, null, null, null, null, 0, 10, "eventTime", "DESC");
        MedicalEventSpecification.createSpecification(nullIds).toPredicate(root2, query2, cb2);
        verify(root2, never()).get("medicationId");

        // Case 3: empty list -> filter not applied
        Root<MedicalEvent> root3 = mock(Root.class);
        CriteriaQuery<?> query3 = mock(CriteriaQuery.class);
        CriteriaBuilder cb3 = mock(CriteriaBuilder.class);
        MedicalEventSearchRequest emptyIds = new MedicalEventSearchRequest(
                null, null, null, null, List.of(), null, null, 0, 10, "eventTime", "DESC");
        MedicalEventSpecification.createSpecification(emptyIds).toPredicate(root3, query3, cb3);
        verify(root3, never()).get("medicationId");
    }
}
