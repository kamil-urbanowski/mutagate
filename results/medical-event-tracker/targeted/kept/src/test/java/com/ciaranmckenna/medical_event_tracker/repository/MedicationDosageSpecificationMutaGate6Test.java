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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate6Test {

    private static Object proxy(Class<?> type, InvocationHandler handler) {
        return Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate6Test.class.getClassLoader(),
                new Class<?>[]{type},
                handler);
    }

    private static Object objectMethod(Object self, java.lang.reflect.Method m, Object[] args) {
        switch (m.getName()) {
            case "hashCode":
                return System.identityHashCode(self);
            case "equals":
                return self == args[0];
            case "toString":
                return "proxy";
            default:
                return null;
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void isAdministeredReturnsWorkingSpecification() {
        Predicate conjunctionMarker = (Predicate) proxy(Predicate.class,
                (self, m, args) -> objectMethod(self, m, args));
        Predicate equalMarker = (Predicate) proxy(Predicate.class,
                (self, m, args) -> objectMethod(self, m, args));
        Path<Object> path = (Path<Object>) proxy(Path.class,
                (self, m, args) -> objectMethod(self, m, args));

        Root<MedicationDosage> root = (Root<MedicationDosage>) proxy(Root.class, (self, m, args) -> {
            if (m.getName().equals("get")) {
                return path;
            }
            return objectMethod(self, m, args);
        });

        CriteriaBuilder cb = (CriteriaBuilder) proxy(CriteriaBuilder.class, (self, m, args) -> {
            if (m.getName().equals("conjunction")) {
                return conjunctionMarker;
            }
            if (m.getName().equals("equal")) {
                return equalMarker;
            }
            return objectMethod(self, m, args);
        });

        Specification<MedicationDosage> nullSpec = MedicationDosageSpecification.isAdministered(null);
        assertNotNull(nullSpec);
        assertSame(conjunctionMarker, nullSpec.toPredicate(root, null, cb));

        Specification<MedicationDosage> trueSpec = MedicationDosageSpecification.isAdministered(Boolean.TRUE);
        assertNotNull(trueSpec);
        Predicate result = trueSpec.toPredicate(root, null, cb);
        assertSame(equalMarker, result);
        assertNotSame(conjunctionMarker, result);
    }
}
