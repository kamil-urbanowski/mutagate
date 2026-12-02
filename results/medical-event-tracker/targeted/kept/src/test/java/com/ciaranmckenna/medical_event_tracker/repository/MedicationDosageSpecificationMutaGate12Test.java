package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageSearchRequest;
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
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate12Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate12Test.class.getClassLoader(),
                new Class<?>[]{type}, handler);
    }

    private static Object objectMethod(Object self, java.lang.reflect.Method m, Object[] args) {
        switch (m.getName()) {
            case "toString":
                return "proxy";
            case "hashCode":
                return System.identityHashCode(self);
            case "equals":
                return self == args[0];
            default:
                return null;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return false;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        return null;
    }

    private static Predicate predicate() {
        return proxy(Predicate.class, (self, m, args) -> {
            if (m.getDeclaringClass() == Object.class) {
                return objectMethod(self, m, args);
            }
            return defaultValue(m.getReturnType());
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private List<String> run(List<DosageSchedule> schedules) {
        List<String> calls = new ArrayList<>();

        Root<MedicationDosage> root = proxy(Root.class, (self, m, args) -> {
            if (m.getDeclaringClass() == Object.class) {
                return objectMethod(self, m, args);
            }
            if (m.getName().equals("get") && args != null && args.length == 1 && args[0] instanceof String) {
                String name = (String) args[0];
                calls.add("get:" + name);
                return proxy(Path.class, (pSelf, pm, pArgs) -> {
                    if (pm.getDeclaringClass() == Object.class) {
                        return objectMethod(pSelf, pm, pArgs);
                    }
                    if (pm.getName().equals("in")) {
                        calls.add("in:" + name);
                        return predicate();
                    }
                    return defaultValue(pm.getReturnType());
                });
            }
            return defaultValue(m.getReturnType());
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (self, m, args) -> {
            if (m.getDeclaringClass() == Object.class) {
                return objectMethod(self, m, args);
            }
            if (Predicate.class.isAssignableFrom(m.getReturnType())) {
                return predicate();
            }
            return defaultValue(m.getReturnType());
        });

        MedicationDosageSearchRequest request = new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, schedules, null, null, null,
                0, 10, "administrationTime", "DESC");

        Specification<MedicationDosage> spec = MedicationDosageSpecification.createSpecification(request);
        spec.toPredicate(root, (CriteriaQuery<?>) null, cb);
        return calls;
    }

    @Test
    void scheduleFilterAppliedOnlyWhenSchedulesNonEmpty() {
        List<String> withSchedules = run(List.of(DosageSchedule.AM, DosageSchedule.PM));
        assertTrue(withSchedules.contains("in:schedule"));

        List<String> withEmpty = run(Collections.emptyList());
        assertFalse(withEmpty.contains("get:schedule"));
        assertFalse(withEmpty.contains("in:schedule"));

        List<String> withNull = run(null);
        assertFalse(withNull.contains("get:schedule"));
        assertFalse(withNull.contains("in:schedule"));
    }
}
