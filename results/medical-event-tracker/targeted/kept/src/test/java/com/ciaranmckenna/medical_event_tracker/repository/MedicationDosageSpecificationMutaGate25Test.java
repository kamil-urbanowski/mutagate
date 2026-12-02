package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate25Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, String name, InvocationHandler custom) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (p, method, args) -> {
                    switch (method.getName()) {
                        case "equals":
                            if (method.getParameterCount() == 1) {
                                return p == args[0];
                            }
                            break;
                        case "hashCode":
                            if (method.getParameterCount() == 0) {
                                return System.identityHashCode(p);
                            }
                            break;
                        case "toString":
                            if (method.getParameterCount() == 0) {
                                return name;
                            }
                            break;
                        default:
                            break;
                    }
                    return custom.invoke(p, method, args);
                });
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasSchedulesReturnsConjunctionForNullOrEmptyAndInPredicateOtherwise() throws Throwable {
        Predicate conjunction = proxy(Predicate.class, "conjunction", (p, m, a) -> null);
        Predicate inPredicate = proxy(Predicate.class, "in", (p, m, a) -> null);

        Path schedulePath = proxy(Path.class, "schedulePath", (p, m, a) ->
                "in".equals(m.getName()) ? inPredicate : null);

        Root<MedicationDosage> root = proxy(Root.class, "root", (p, m, a) ->
                "get".equals(m.getName()) ? schedulePath : null);

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, "cb", (p, m, a) ->
                "conjunction".equals(m.getName()) ? conjunction : null);

        Specification<MedicationDosage> nullSpec = MedicationDosageSpecification.hasSchedules(null);
        assertSame(conjunction, nullSpec.toPredicate(root, null, cb));

        Specification<MedicationDosage> emptySpec =
                MedicationDosageSpecification.hasSchedules(new ArrayList<DosageSchedule>());
        assertSame(conjunction, emptySpec.toPredicate(root, null, cb));

        Specification<MedicationDosage> filledSpec =
                MedicationDosageSpecification.hasSchedules(List.of(DosageSchedule.AM, DosageSchedule.PM));
        assertSame(inPredicate, filledSpec.toPredicate(root, null, cb));
    }
}
