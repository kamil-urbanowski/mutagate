package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Mutation test guard for {@link FieldType#allKeys()}.
 *
 * <p>Ensures that the static method returns a list containing all enum keys. If the implementation
 * is replaced with {@link java.util.Collections#emptyList()}, this test will fail.
 */
@DisplayName("FieldType allKeys() mutation guard")
class FieldTypeMutaGate1Test {

    @Test
    @DisplayName("allKeys should return a non‑empty list of enum keys")
    void allKeysShouldReturnKeysOfAllValues() {
        List<String> keys = FieldType.allKeys();
        // The list must not be empty.
        assertThat(keys).isNotEmpty();

        // It should contain one entry per enum constant.
        assertThat(keys).hasSize(FieldType.values().length);

        // Each enum constant's key must appear in the returned list.
        for (FieldType type : FieldType.values()) {
            assertThat(keys).contains(type.key());
        }
    }
}
