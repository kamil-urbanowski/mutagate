package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class MedicalEventSpecificationMutaGate6Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasMedicationIds_usesInPredicateOnlyWhenListHasElements() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<Object> medicationPath = mock(Path.class);
        Predicate inPredicate = mock(Predicate.class);
        Predicate conjunction = mock(Predicate.class);

        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        doReturn(medicationPath).when(root).get("medicationId");
        doReturn(inPredicate).when(medicationPath).in(ids);
        doReturn(conjunction).when(cb).conjunction();

        // Non-empty list: the "in" predicate on medicationId is returned
        Predicate result = MedicalEventSpecification.hasMedicationIds(ids)
                .toPredicate(root, query, cb);
        assertSame(inPredicate, result);
        verify(root).get("medicationId");
        verify(medicationPath).in(ids);

        // Null list: conjunction returned, root not touched
        Root<MedicalEvent> root2 = mock(Root.class);
        Predicate nullResult = MedicalEventSpecification.hasMedicationIds(null)
                .toPredicate(root2, query, cb);
        assertSame(conjunction, nullResult);
        verifyNoInteractions(root2);

        // Empty list: conjunction returned, root not touched
        Root<MedicalEvent> root3 = mock(Root.class);
        Predicate emptyResult = MedicalEventSpecification.hasMedicationIds(new ArrayList<>())
                .toPredicate(root3, query, cb);
        assertSame(conjunction, emptyResult);
        verifyNoInteractions(root3);
    }
}
