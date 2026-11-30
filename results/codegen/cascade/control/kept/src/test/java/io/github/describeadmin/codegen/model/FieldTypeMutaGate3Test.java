package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for {@link FieldType#of(String)}.
 */
class FieldTypeMutaGate3Test {

    @Test
    void of_ReturnsCorrectEnumForCaseInsensitiveKeyAndEmptyForUnknown() {
        // Verify that each declared enum value is returned correctly for its key,
        // irrespective of case.
        for (FieldType ft : FieldType.values()) {
            String key = ft.key();

            // exact case
            Optional<FieldType> optExact = FieldType.of(key);
            assertThat(optExact).hasValue(ft);

            // upper case
            Optional<FieldType> optUpper = FieldType.of(key.toUpperCase());
            assertThat(optUpper).hasValue(ft);

            // lower case
            Optional<FieldType> optLower = FieldType.of(key.toLowerCase());
            assertThat(optLower).hasValue(ft);
        }

        // Unknown keys must result in an empty Optional
        assertThat(FieldType.of("unknownKey")).isEmpty();
    }
}
