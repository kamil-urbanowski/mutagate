package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test the {@link FieldType#key()} method to ensure it returns the exact key
 * value defined in the enum declaration and that it remains stable.
 */
class FieldTypeMutaGate5Test {

    @Test
    void keyMatchesEnumConstantNameAndIsStable() {
        // In the current code each key is simply the enum name in lower case.
        for (FieldType type : FieldType.values()) {
            // key() should equal the enum name converted to lower case
            assertThat(type.key())
                    .as("key() of %s should match its lower‑case name", type)
                    .isEqualTo(type.name().toLowerCase());

            // Calling key() repeatedly must return the same value
            assertThat(type.key())
                    .as("key() should be stable across invocations")
                    .isEqualTo(type.key());
        }
    }
}
