package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate11Test {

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

    private static Predicate newPredicate() {
        return (Predicate) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate11Test.class.getClassLoader(),
                new Class<?>[]{Predicate.class},
                MedicationDosageSpecificationMutaGate11Test::handleObjectMethod);
    }

    @Test
    @SuppressWarnings("unchecked")
    void nonEmptySchedulesAddsInPredicateOnScheduleField() {
        List<Object[]> inCalls = new ArrayList<>();
        List<String> inFields = new ArrayList<>();

        ClassLoader cl = getClass().getClassLoader();

        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                cl, new Class<?>[]{Root.class}, (proxy, method, args) -> {
                    if (method.getName().equals("get") && args != null && args.length == 1
                            && args[0] instanceof String) {
                        String name = (String) args[0];
                        InvocationHandler pathHandler = (p, m, a) -> {
                            if (m.getName().equals("in")) {
                                inFields.add(name);
                                inCalls.add(a);
                                return newPredicate();
                            }
                            return handleObjectMethod(p, m, a);
                        };
                        return Proxy.newProxyInstance(cl, new Class<?>[]{Path.class}, pathHandler);
                    }
                    return handleObjectMethod(proxy, method, args);
                });

        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                cl, new Class<?>[]{CriteriaBuilder.class}, (proxy, method, args) -> {
                    if (Predicate.class.isAssignableFrom(method.getReturnType())) {
                        return newPredicate();
                    }
                    return handleObjectMethod(proxy, method, args);
                });

        List<DosageSchedule> schedules = List.of(DosageSchedule.AM, DosageSchedule.PM);
        MedicationDosageSearchRequest request = new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, schedules, null, null, null, null, null, null, null);

        Specification<MedicationDosage> spec = MedicationDosageSpecification.createSpecification(request);
        Predicate result = spec.toPredicate(root, null, cb);

        assertNotNull(result);
        assertEquals(List.of("schedule"), inFields);
        assertTrue(inCalls.get(0).length == 1 && schedules.equals(inCalls.get(0)[0]));
    }
}
