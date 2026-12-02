package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class MedicalEventSpecificationMutaGate10Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void patientIdPredicateAddedOnlyWhenPatientIdPresent() {
        UUID patientId = UUID.randomUUID();

        // Case 1: patientId present -> equal predicate must be created
        Root<MedicalEvent> root1 = mock(Root.class);
        CriteriaQuery<?> query1 = mock(CriteriaQuery.class);
        CriteriaBuilder cb1 = mock(CriteriaBuilder.class);
        Path<Object> path1 = mock(Path.class);
        doReturn(path1).when(root1).get("patientId");

        MedicalEventSearchRequest withPatient = new MedicalEventSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null, null);

        Specification<MedicalEvent> spec1 = MedicalEventSpecification.createSpecification(withPatient);
        spec1.toPredicate(root1, query1, cb1);

        verify(cb1, times(1)).equal(eq(path1), eq(patientId));

        // Case 2: patientId absent -> no equal predicate must be created
        Root<MedicalEvent> root2 = mock(Root.class);
        CriteriaQuery<?> query2 = mock(CriteriaQuery.class);
        CriteriaBuilder cb2 = mock(CriteriaBuilder.class);
        Path<Object> path2 = mock(Path.class);
        doReturn(path2).when(root2).get("patientId");

        MedicalEventSearchRequest withoutPatient = new MedicalEventSearchRequest(
                null, null, null, null, null, null, null, null, null, null, null);

        Specification<MedicalEvent> spec2 = MedicalEventSpecification.createSpecification(withoutPatient);
        spec2.toPredicate(root2, query2, cb2);

        verify(cb2, never()).equal(any(Expression.class), (Object) any());
        verify(cb2, never()).equal(any(Expression.class), any(Expression.class));
        verify(root2, never()).get("patientId");
    }
}
