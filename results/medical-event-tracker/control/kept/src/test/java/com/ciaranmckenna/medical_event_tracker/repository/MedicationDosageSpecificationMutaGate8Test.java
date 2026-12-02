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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate8Test {

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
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
                type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    void hasPatientIdBuildsEqualityPredicateOnPatientIdAttribute() {
        UUID patientId = UUID.randomUUID();

        List<String> requestedAttributes = new ArrayList<>();
        List<Object[]> equalCalls = new ArrayList<>();

        Path<?> patientPath = proxy(Path.class, (p, m, a) -> objectMethod(p, m, a));
        Predicate resultPredicate = proxy(Predicate.class, (p, m, a) -> objectMethod(p, m, a));

        @SuppressWarnings("unchecked")
        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get") && a != null && a.length == 1 && a[0] instanceof String) {
                requestedAttributes.add((String) a[0]);
                return patientPath;
            }
            return objectMethod(p, m, a);
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getName().equals("equal")) {
                equalCalls.add(a);
                return resultPredicate;
            }
            return objectMethod(p, m, a);
        });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasPatientId(patientId);
        assertNotNull(spec);

        Predicate result = spec.toPredicate(root, null, cb);

        assertSame(resultPredicate, result);
        assertEquals(List.of("patientId"), requestedAttributes);
        assertEquals(1, equalCalls.size());
        assertEquals(2, equalCalls.get(0).length);
        assertSame(patientPath, equalCalls.get(0)[0]);
        assertEquals(patientId, equalCalls.get(0)[1]);
    }
}
