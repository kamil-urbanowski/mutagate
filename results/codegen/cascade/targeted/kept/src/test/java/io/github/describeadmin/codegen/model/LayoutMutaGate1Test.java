package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Locale;

class LayoutMutaGate1Test {

    @Test
    void keyProducesCorrectLowercaseIdentifier() {
        for (Layout layout : Layout.values()) {
            String expected = layout.name().toLowerCase(Locale.ROOT);
            assertThat(layout.key())
                .describedAs("key for %s", layout)
                .isEqualTo(expected)
                .isNotEmpty();
        }
    }
}
