package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate14Test {

    private static Object make(Class<?> type, List<String> calls, List<Object> gteArgs) {
        return Proxy.newProxyInstance(
                MedicationDosageSpecification.class.getClassLoader(),
                new Class<?>[]{type},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (method.getDeclaringClass() == Object.class) {
                        switch (name) {
                            case "toString":
                                return "proxy-" + type.getSimpleName();
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return proxy == args[0];
                            default:
                                return null;
                        }
                    }
                    if (type == CriteriaBuilder.class) {
                        calls.add(name);
                        if (name.equals("greaterThanOrEqualTo") && args != null && args.length > 1) {
                            gteArgs.add(args[1]);
                        }
                    }
                    Class<?> rt = method.getReturnType();
                    if (rt == void.class) {
                        return null;
                    }
                    if (rt == boolean.class) {
                        return false;
                    }
                    if (rt == int.class) {
                        return 0;
                    }
                    if (rt == long.class) {
                        return 0L;
                    }
                    if (rt.isInterface()) {
                        return make(rt, calls, gteArgs);
                    }
                    return null;
                });
    }

    private List<String> run(MedicationDosageSearchRequest request, List<Object> gteArgs) {
        List<String> calls = new ArrayList<>();
        CriteriaBuilder cb = (CriteriaBuilder) make(CriteriaBuilder.class, calls, gteArgs);
        @SuppressWarnings("unchecked")
        Root<MedicationDosage> root = (Root<MedicationDosage>) make(Root.class, calls, gteArgs);
        Specification<MedicationDosage> spec = MedicationDosageSpecification.createSpecification(request);
        spec.toPredicate(root, null, cb);
        return calls;
    }

    @Test
    void startDateAddsGreaterThanOrEqualPredicateOnlyWhenPresent() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 2, 3, 4);

        List<Object> gteWith = new ArrayList<>();
        List<String> callsWith = run(new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, start, null, null, null, null, null), gteWith);

        assertEquals(1, callsWith.stream().filter("greaterThanOrEqualTo"::equals).count());
        assertEquals(List.of((Object) start), gteWith);
        assertTrue(callsWith.stream().noneMatch("lessThanOrEqualTo"::equals));

        List<Object> gteWithout = new ArrayList<>();
        List<String> callsWithout = run(new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, null, null, null, null, null, null), gteWithout);

        assertTrue(callsWithout.stream().noneMatch("greaterThanOrEqualTo"::equals));
        assertTrue(gteWithout.isEmpty());
    }
}
