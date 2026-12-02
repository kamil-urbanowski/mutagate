package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate7Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasPatientId_buildsEqualityPredicateOnPatientIdAttribute() {
        UUID patientId = UUID.randomUUID();

        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Path patientIdPath = mock(Path.class);
        Predicate expected = mock(Predicate.class);

        when(root.get("patientId")).thenReturn(patientIdPath);
        when(criteriaBuilder.equal(patientIdPath, (Object) patientId)).thenReturn(expected);

        Specification<MedicalEvent> specification = MedicalEventSpecification.hasPatientId(patientId);
        assertNotNull(specification);

        Predicate actual = specification.toPredicate(root, query, criteriaBuilder);

        assertSame(expected, actual);
        verify(root).get("patientId");
        verify(criteriaBuilder).equal(patientIdPath, (Object) patientId);
        verifyNoMoreInteractions(criteriaBuilder);
    }
}
