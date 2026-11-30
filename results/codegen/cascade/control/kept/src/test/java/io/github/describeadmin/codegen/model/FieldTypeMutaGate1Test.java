package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that the constructor of {@link FieldType} assigns a unique key
 * to each enum constant.  The uniqueness of keys is important because
 * {@link FieldType#of(String)} relies on a key lookup.  No existing test
 * checks for key collisions, so this test ensures the constructor is
 * giving distinct identifiers for every type.
 */
@DisplayName("FieldType constructor: unique keys")
class FieldTypeMutaGate1Test {

    @Test
    @DisplayName("each enum constant has a unique key")
    void eachEnumHasUniqueKey() {
        Set<String> seenKeys = new HashSet<>();
        for (FieldType type : FieldType.values()) {
            String key = type.key();
            assertThat(seenKeys.add(key)).as("Key '%s' is duplicated", key)
                    .isTrue(); // will be true if this key hasn't been seen before
        }
        assertThat(seenKeys).as("All keys should be unique")
                .hasSize(FieldType.values().length);
    }
}
