package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate17Test {

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0d;
        if (type == float.class) return 0f;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return (char) 0;
        return null;
    }

    private static Object handleObjectMethod(Object proxy, java.lang.reflect.Method m, Object[] args) {
        switch (m.getName()) {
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
                MedicationDosageSpecificationMutaGate17Test.class.getClassLoader(),
                new Class<?>[]{type}, handler);
    }

    private static Predicate predicateProxy() {
        return proxy(Predicate.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return handleObjectMethod(p, m, a);
            }
            return defaultValue(m.getReturnType());
        });
    }

    private static final class Recorder {
        final List<Object[]> gteCalls = new ArrayList<>();
        final List<Object[]> lteCalls = new ArrayList<>();
        final Predicate result = predicateProxy();
        Predicate[] andArgs;
    }

    private static Predicate run(Specification<MedicationDosage> spec, Recorder rec) {
        Path<?> path = proxy(Path.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return handleObjectMethod(p, m, a);
            }
            return defaultValue(m.getReturnType());
        });
        @SuppressWarnings("unchecked")
        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return handleObjectMethod(p, m, a);
            }
            if (m.getName().equals("get")) {
                return path;
            }
            return defaultValue(m.getReturnType());
        });
        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return handleObjectMethod(p, m, a);
            }
            switch (m.getName()) {
                case "greaterThanOrEqualTo":
                    rec.gteCalls.add(a);
                    return predicateProxy();
                case "lessThanOrEqualTo":
                    rec.lteCalls.add(a);
                    return predicateProxy();
                case "and":
                    if (a != null && a.length == 1 && a[0] instanceof Predicate[]) {
                        rec.andArgs = (Predicate[]) a[0];
                    }
                    return rec.result;
                default:
                    return defaultValue(m.getReturnType());
            }
        });
        return spec.toPredicate(root, null, cb);
    }

    @Test
    void hasDateRangeAppliesStartBoundOnlyWhenStartDateIsPresent() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 20, 0);

        // Start null, end present: no lower bound must be added
        Recorder noStart = new Recorder();
        Predicate r1 = run(MedicationDosageSpecification.hasDateRange(null, end), noStart);
        assertSame(noStart.result, r1);
        assertEquals(0, noStart.gteCalls.size());
        assertEquals(1, noStart.lteCalls.size());
        assertSame(end, noStart.lteCalls.get(0)[1]);
        assertEquals(1, noStart.andArgs.length);

        // Start present, end null: lower bound must be added
        Recorder noEnd = new Recorder();
        Predicate r2 = run(MedicationDosageSpecification.hasDateRange(start, null), noEnd);
        assertSame(noEnd.result, r2);
        assertEquals(1, noEnd.gteCalls.size());
        assertSame(start, noEnd.gteCalls.get(0)[1]);
        assertEquals(0, noEnd.lteCalls.size());
        assertEquals(1, noEnd.andArgs.length);

        // Both null: nothing added
        Recorder none = new Recorder();
        run(MedicationDosageSpecification.hasDateRange(null, null), none);
        assertEquals(0, none.gteCalls.size());
        assertEquals(0, none.lteCalls.size());
        assertTrue(none.andArgs.length == 0);
    }
}
