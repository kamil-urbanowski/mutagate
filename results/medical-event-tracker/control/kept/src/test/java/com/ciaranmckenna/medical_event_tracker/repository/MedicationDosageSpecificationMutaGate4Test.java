package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate4Test {

    private final List<String> getCalls = new ArrayList<>();
    private final List<Object> inArgs = new ArrayList<>();
    private final List<Class<?>> inParamTypes = new ArrayList<>();
    private int conjunctionCalls = 0;

    private final Predicate inPredicate = proxy(Predicate.class, (p, m, a) -> defaultObject(p, m, a));
    private final Predicate conjunctionPredicate = proxy(Predicate.class, (p, m, a) -> defaultObject(p, m, a));

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    private static Object defaultObject(Object proxy, Method m, Object[] args) {
        switch (m.getName()) {
            case "equals":
                return proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return "proxy";
            default:
                throw new UnsupportedOperationException(m.getName());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Predicate apply(Specification<MedicationDosage> spec) {
        Path<Object> path = proxy(Path.class, (p, m, a) -> {
            if (m.getName().equals("in")) {
                inArgs.add(a[0]);
                inParamTypes.add(m.getParameterTypes()[0]);
                return inPredicate;
            }
            return defaultObject(p, m, a);
        });
        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                getCalls.add(String.valueOf(a[0]));
                return path;
            }
            return defaultObject(p, m, a);
        });
        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getName().equals("conjunction")) {
                conjunctionCalls++;
                return conjunctionPredicate;
            }
            return defaultObject(p, m, a);
        });
        CriteriaQuery<?> query = proxy(CriteriaQuery.class, (p, m, a) -> defaultObject(p, m, a));
        return spec.toPredicate(root, (CriteriaQuery) query, cb);
    }

    @Test
    void hasSchedulesUsesInClauseOnScheduleAttributeAndConjunctionWhenEmptyOrNull() {
        List<DosageSchedule> schedules = List.of(DosageSchedule.AM, DosageSchedule.BEDTIME);

        Predicate result = apply(MedicationDosageSpecification.hasSchedules(schedules));

        assertSame(inPredicate, result);
        assertEquals(List.of("schedule"), getCalls);
        assertEquals(1, inArgs.size());
        assertTrue(Collection.class.isAssignableFrom(inParamTypes.get(0)));
        assertSame(schedules, inArgs.get(0));
        assertEquals(0, conjunctionCalls);

        // Empty list: conjunction, no attribute access
        getCalls.clear();
        inArgs.clear();
        inParamTypes.clear();
        Predicate emptyResult = apply(MedicationDosageSpecification.hasSchedules(List.of()));
        assertSame(conjunctionPredicate, emptyResult);
        assertEquals(1, conjunctionCalls);
        assertTrue(getCalls.isEmpty());
        assertTrue(inArgs.isEmpty());

        // Null list: conjunction, no attribute access
        Predicate nullResult = apply(MedicationDosageSpecification.hasSchedules(null));
        assertSame(conjunctionPredicate, nullResult);
        assertEquals(2, conjunctionCalls);
        assertTrue(getCalls.isEmpty());
        assertTrue(inArgs.isEmpty());
    }
}
