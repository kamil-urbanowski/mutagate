package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate2Test {

    private static Object objectMethod(Object proxy, java.lang.reflect.Method m, Object[] args, String name) {
        switch (m.getName()) {
            case "toString":
                return name;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            default:
                return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }

    private static List<Object> run(LocalDateTime start, LocalDateTime end, List<Predicate> andArgsOut) {
        List<Object> log = new ArrayList<>();
        List<Predicate> created = new ArrayList<>();

        Object path = proxy(jakarta.persistence.criteria.Path.class,
                (p, m, a) -> objectMethod(p, m, a, "path:administrationTime"));

        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                log.add("get:" + a[0]);
                return path;
            }
            return objectMethod(p, m, a, "root");
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            String n = m.getName();
            if (n.equals("greaterThanOrEqualTo") || n.equals("lessThanOrEqualTo")) {
                log.add(n + ":" + a[0] + ":" + a[1]);
                Predicate pr = proxy(Predicate.class, (pp, mm, aa) -> objectMethod(pp, mm, aa, "pred"));
                created.add(pr);
                return pr;
            }
            if (n.equals("and") && a.length == 1 && a[0] instanceof Predicate[]) {
                Predicate[] arr = (Predicate[]) a[0];
                log.add("and:" + arr.length);
                andArgsOut.addAll(Arrays.asList(arr));
                return proxy(Predicate.class, (pp, mm, aa) -> objectMethod(pp, mm, aa, "and-result"));
            }
            return objectMethod(p, m, a, "cb");
        });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasDateRange(start, end);
        Predicate result = spec.toPredicate(root, null, cb);
        log.add("result:" + result);
        // sanity: the and() received exactly the predicates created, in order
        assertEquals(created, andArgsOut);
        for (int i = 0; i < created.size(); i++) {
            assertSame(created.get(i), andArgsOut.get(i));
        }
        return log;
    }

    @Test
    void hasDateRangeAppliesOnlyProvidedBoundsOnAdministrationTime() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 20, 0);
        String path = "path:administrationTime";

        assertEquals(List.of(
                "get:administrationTime",
                "greaterThanOrEqualTo:" + path + ":" + start,
                "get:administrationTime",
                "lessThanOrEqualTo:" + path + ":" + end,
                "and:2",
                "result:and-result"),
                run(start, end, new ArrayList<>()));

        assertEquals(List.of(
                "get:administrationTime",
                "greaterThanOrEqualTo:" + path + ":" + start,
                "and:1",
                "result:and-result"),
                run(start, null, new ArrayList<>()));

        assertEquals(List.of(
                "get:administrationTime",
                "lessThanOrEqualTo:" + path + ":" + end,
                "and:1",
                "result:and-result"),
                run(null, end, new ArrayList<>()));

        assertEquals(List.of(
                "and:0",
                "result:and-result"),
                run(null, null, new ArrayList<>()));
    }
}
