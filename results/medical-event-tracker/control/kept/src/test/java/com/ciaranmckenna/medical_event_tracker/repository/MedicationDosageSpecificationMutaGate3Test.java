package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate3Test {

    @FunctionalInterface
    private interface Handler {
        Object handle(Method method, Object[] args);
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, String name, Handler handler) {
        InvocationHandler ih = (p, method, args) -> {
            switch (method.getName()) {
                case "hashCode":
                    if (method.getParameterCount() == 0) {
                        return System.identityHashCode(p);
                    }
                    break;
                case "equals":
                    if (method.getParameterCount() == 1) {
                        return p == args[0];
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
            return handler.handle(method, args);
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, ih);
    }

    private static final class Fixture {
        final List<String> getCalls = new ArrayList<>();
        final List<Object> inArgs = new ArrayList<>();
        final List<String> builderCalls = new ArrayList<>();
        final Predicate inPredicate = proxy(Predicate.class, "inPredicate", (m, a) -> {
            throw new UnsupportedOperationException(m.getName());
        });
        final Predicate conjunction = proxy(Predicate.class, "conjunction", (m, a) -> {
            throw new UnsupportedOperationException(m.getName());
        });
        final Path<?> path = proxy(Path.class, "path", (m, a) -> {
            if (m.getName().equals("in")) {
                assertEquals(1, a.length);
                assertTrue(a[0] instanceof Collection);
                inArgs.add(a[0]);
                return inPredicate;
            }
            throw new UnsupportedOperationException(m.getName());
        });
        final CriteriaBuilder cb = proxy(CriteriaBuilder.class, "cb", (m, a) -> {
            builderCalls.add(m.getName());
            if (m.getName().equals("conjunction")) {
                return conjunction;
            }
            throw new UnsupportedOperationException(m.getName());
        });

        @SuppressWarnings("unchecked")
        final Root<MedicationDosage> root = proxy(Root.class, "root", (m, a) -> {
            if (m.getName().equals("get") && a.length == 1 && a[0] instanceof String) {
                getCalls.add((String) a[0]);
                return path;
            }
            throw new UnsupportedOperationException(m.getName());
        });
    }

    @Test
    void hasMedicationIdsUsesInPredicateOnlyForNonEmptyListAndConjunctionOtherwise() {
        // Non-empty list: IN predicate on "medicationId", no conjunction
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());
        Fixture f1 = new Fixture();
        Predicate result1 = MedicationDosageSpecification.hasMedicationIds(ids)
                .toPredicate(f1.root, null, f1.cb);
        assertSame(f1.inPredicate, result1);
        assertEquals(List.of("medicationId"), f1.getCalls);
        assertEquals(1, f1.inArgs.size());
        assertEquals(ids, f1.inArgs.get(0));
        assertTrue(f1.builderCalls.isEmpty());

        // Null list: conjunction, attribute never touched
        Fixture f2 = new Fixture();
        Predicate result2 = MedicationDosageSpecification.hasMedicationIds(null)
                .toPredicate(f2.root, null, f2.cb);
        assertSame(f2.conjunction, result2);
        assertTrue(f2.getCalls.isEmpty());
        assertTrue(f2.inArgs.isEmpty());
        assertEquals(List.of("conjunction"), f2.builderCalls);

        // Empty list: conjunction, attribute never touched
        Fixture f3 = new Fixture();
        Predicate result3 = MedicationDosageSpecification.hasMedicationIds(new ArrayList<>())
                .toPredicate(f3.root, null, f3.cb);
        assertSame(f3.conjunction, result3);
        assertTrue(f3.getCalls.isEmpty());
        assertTrue(f3.inArgs.isEmpty());
        assertEquals(List.of("conjunction"), f3.builderCalls);
    }
}
