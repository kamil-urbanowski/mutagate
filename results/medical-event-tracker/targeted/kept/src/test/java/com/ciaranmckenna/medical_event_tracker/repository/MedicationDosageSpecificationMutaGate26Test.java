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
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate26Test {

    private static Object objectMethod(Object proxy, java.lang.reflect.Method method, Object[] args, String label) {
        switch (method.getName()) {
            case "toString":
                return label;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            default:
                throw new UnsupportedOperationException(method.getName());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, String label, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[] {type},
                (p, m, a) -> {
                    if (m.getDeclaringClass() == Object.class) {
                        return objectMethod(p, m, a, label);
                    }
                    return handler.invoke(p, m, a);
                });
    }

    @Test
    void hasSchedulesReturnsConjunctionForNullOrEmptyAndInPredicateOtherwise() throws Exception {
        Predicate conjunction = proxy(Predicate.class, "conjunction", (p, m, a) -> {
            throw new UnsupportedOperationException(m.getName());
        });
        Predicate inPredicate = proxy(Predicate.class, "in", (p, m, a) -> {
            throw new UnsupportedOperationException(m.getName());
        });

        List<Object> capturedInArgs = new ArrayList<>();
        List<String> requestedPaths = new ArrayList<>();

        Path<?> schedulePath = proxy(Path.class, "schedulePath", (p, m, a) -> {
            if (m.getName().equals("in")) {
                capturedInArgs.add(a[0]);
                return inPredicate;
            }
            throw new UnsupportedOperationException(m.getName());
        });

        @SuppressWarnings("unchecked")
        Root<MedicationDosage> root = proxy(Root.class, "root", (p, m, a) -> {
            if (m.getName().equals("get")) {
                requestedPaths.add(String.valueOf(a[0]));
                return schedulePath;
            }
            throw new UnsupportedOperationException(m.getName());
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, "cb", (p, m, a) -> {
            if (m.getName().equals("conjunction")) {
                return conjunction;
            }
            throw new UnsupportedOperationException(m.getName());
        });

        // null list -> conjunction
        Specification<MedicationDosage> nullSpec = MedicationDosageSpecification.hasSchedules(null);
        assertSame(conjunction, nullSpec.toPredicate(root, null, cb));

        // empty list -> conjunction
        Specification<MedicationDosage> emptySpec =
                MedicationDosageSpecification.hasSchedules(Collections.emptyList());
        assertSame(conjunction, emptySpec.toPredicate(root, null, cb));
        assertTrue(capturedInArgs.isEmpty());

        // non-empty list -> in predicate on "schedule"
        List<DosageSchedule> schedules = List.of(DosageSchedule.AM, DosageSchedule.PM);
        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasSchedules(schedules);
        assertSame(inPredicate, spec.toPredicate(root, null, cb));
        assertEquals(List.of("schedule"), requestedPaths);
        assertEquals(1, capturedInArgs.size());
        assertSame(schedules, capturedInArgs.get(0));
    }
}
