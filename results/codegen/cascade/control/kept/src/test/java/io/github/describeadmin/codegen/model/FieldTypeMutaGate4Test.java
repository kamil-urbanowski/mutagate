package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FieldTypeMutaGate4Test {

    @Test
    void allKeys_returnsExpectedListAndIsImmutable() {
        List<String> keys = FieldType.allKeys();

        // 1. Size matches number of enum constants
        assertThat(keys).hasSize(FieldType.values().length);

        // 2. Order and values match the enum declaration
        List<String> expected = new ArrayList<>();
        for (FieldType ft : FieldType.values()) {
            expected.add(ft.key());
        }
        assertThat(keys).containsExactlyElementsOf(expected);

        // 3. Returned list is unmodifiable (Java 17+ toList returns an unmodifiable list)
        assertThatThrownBy(() -> keys.add("extra"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
