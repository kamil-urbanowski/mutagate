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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate5Test {

    private static Object handleObjectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "toString":
                return "proxy";
            default:
                return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate5Test.class.getClassLoader(),
                new Class<?>[]{type}, handler);
    }

    private static class Call {
        final String name;
        final Object[] args;

        Call(String name, Object[] args) {
            this.name = name;
            this.args = args;
        }
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void isAdministeredBuildsConjunctionForNullAndEqualityOtherwise() {
        List<Call> calls = new ArrayList<>();
        List<String> pathRequests = new ArrayList<>();

        Path<?> path = proxy(Path.class, (p, m, a) -> handleObjectMethod(p, m, a));
        Predicate conjunction = proxy(Predicate.class, (p, m, a) -> handleObjectMethod(p, m, a));
        Predicate equalPredicate = proxy(Predicate.class, (p, m, a) -> handleObjectMethod(p, m, a));

        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                pathRequests.add((String) a[0]);
                return path;
            }
            return handleObjectMethod(p, m, a);
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return handleObjectMethod(p, m, a);
            }
            calls.add(new Call(m.getName(), a));
            if (m.getName().equals("conjunction")) {
                return conjunction;
            }
            if (m.getName().equals("equal")) {
                return equalPredicate;
            }
            return null;
        });

        // null -> conjunction, no path access, no equal
        Predicate nullResult = MedicationDosageSpecification.isAdministered(null)
                .toPredicate(root, null, cb);
        assertSame(conjunction, nullResult);
        assertEquals(1, calls.size());
        assertEquals("conjunction", calls.get(0).name);
        assertTrue(pathRequests.isEmpty());

        // false -> equal(path "administered", false)
        calls.clear();
        Predicate falseResult = MedicationDosageSpecification.isAdministered(Boolean.FALSE)
                .toPredicate(root, null, cb);
        assertSame(equalPredicate, falseResult);
        assertEquals(1, calls.size());
        assertEquals("equal", calls.get(0).name);
        assertSame(path, calls.get(0).args[0]);
        assertEquals(Boolean.FALSE, calls.get(0).args[1]);
        assertEquals(List.of("administered"), pathRequests);

        // true -> equal(path "administered", true)
        calls.clear();
        pathRequests.clear();
        Predicate trueResult = MedicationDosageSpecification.isAdministered(Boolean.TRUE)
                .toPredicate(root, null, cb);
        assertSame(equalPredicate, trueResult);
        assertEquals(1, calls.size());
        assertEquals("equal", calls.get(0).name);
        assertSame(path, calls.get(0).args[0]);
        assertEquals(Boolean.TRUE, calls.get(0).args[1]);
        assertEquals(List.of("administered"), pathRequests);
    }
}
