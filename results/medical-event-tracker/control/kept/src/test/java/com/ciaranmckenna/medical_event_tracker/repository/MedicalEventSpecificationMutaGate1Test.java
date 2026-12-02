package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicalEventSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MedicalEventSpecificationMutaGate1Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void createSpecification_withAllFilters_combinesAllPredicatesInOrderWithLowercasedUntrimmedPattern() {
        UUID patientId = UUID.randomUUID();
        List<MedicalEventCategory> categories = List.of(MedicalEventCategory.SYMPTOM);
        List<MedicalEventSeverity> severities = List.of(MedicalEventSeverity.SEVERE);
        List<UUID> medicationIds = List.of(UUID.randomUUID());
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 12, 31, 23, 59);

        MedicalEventSearchRequest request = new MedicalEventSearchRequest(
                patientId, " HeAdAche ", categories, severities, medicationIds,
                start, end, 0, 10, "eventTime", "DESC");

        Map<String, Predicate> byMethod = new HashMap<>();
        List<Object[]> likeCalls = new ArrayList<>();
        Map<Object, Expression> lowered = new IdentityHashMap<>();
        List<Object> andArgs = new ArrayList<>();

        Answer<Object> cbAnswer = inv -> {
            String name = inv.getMethod().getName();
            if (name.equals("lower")) {
                Object arg = inv.getArgument(0);
                Expression e = lowered.get(arg);
                if (e == null) {
                    e = mock(Expression.class);
                    lowered.put(arg, e);
                }
                return e;
            }
            if (inv.getMethod().getReturnType() == Predicate.class) {
                Predicate p = mock(Predicate.class);
                if (name.equals("like")) {
                    likeCalls.add(inv.getArguments());
                } else if (name.equals("and")) {
                    andArgs.addAll(Arrays.asList(inv.getArguments()));
                } else {
                    byMethod.put(name, p);
                }
                return p;
            }
            return null;
        };

        Map<Object, Predicate> inPredicates = new IdentityHashMap<>();
        Answer<Object> pathAnswer = inv -> {
            if (inv.getMethod().getName().equals("in")
                    && inv.getMethod().getReturnType() == Predicate.class) {
                Predicate p = mock(Predicate.class);
                inPredicates.put(inv.getMock(), p);
                return p;
            }
            return null;
        };

        CriteriaBuilder cb = mock(CriteriaBuilder.class, cbAnswer);
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);

        Path patientPath = mock(Path.class, pathAnswer);
        Path titlePath = mock(Path.class, pathAnswer);
        Path descriptionPath = mock(Path.class, pathAnswer);
        Path categoryPath = mock(Path.class, pathAnswer);
        Path severityPath = mock(Path.class, pathAnswer);
        Path medicationPath = mock(Path.class, pathAnswer);
        Path eventTimePath = mock(Path.class, pathAnswer);

        doReturn(patientPath).when(root).get("patientId");
        doReturn(titlePath).when(root).get("title");
        doReturn(descriptionPath).when(root).get("description");
        doReturn(categoryPath).when(root).get("category");
        doReturn(severityPath).when(root).get("severity");
        doReturn(medicationPath).when(root).get("medicationId");
        doReturn(eventTimePath).when(root).get("eventTime");

        Specification<MedicalEvent> spec = MedicalEventSpecification.createSpecification(request);
        Predicate result = spec.toPredicate(root, query, cb);

        assertThat(result).isNotNull();

        // Text search: lowercased, but not trimmed, applied to both title and description
        assertThat(likeCalls).hasSize(2);
        assertThat(likeCalls.get(0)[0]).isSameAs(lowered.get(titlePath));
        assertThat(likeCalls.get(0)[1]).isEqualTo("% headache %");
        assertThat(likeCalls.get(1)[0]).isSameAs(lowered.get(descriptionPath));
        assertThat(likeCalls.get(1)[1]).isEqualTo("% headache %");

        verify(cb).equal(patientPath, patientId);
        verify(categoryPath).in(categories);
        verify(severityPath).in(severities);
        verify(medicationPath).in(medicationIds);
        verify(cb).greaterThanOrEqualTo(eventTimePath, start);
        verify(cb).lessThanOrEqualTo(eventTimePath, end);

        // All seven predicates are combined with AND, in declared order
        assertThat(andArgs).hasSize(7);
        assertThat(andArgs).containsExactly(
                byMethod.get("equal"),
                byMethod.get("or"),
                inPredicates.get(categoryPath),
                inPredicates.get(severityPath),
                inPredicates.get(medicationPath),
                byMethod.get("greaterThanOrEqualTo"),
                byMethod.get("lessThanOrEqualTo"));
    }
}
