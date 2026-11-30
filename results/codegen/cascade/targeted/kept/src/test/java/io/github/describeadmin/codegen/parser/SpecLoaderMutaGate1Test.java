package io.github.describeadmin.codegen.parser;

import io.github.describeadmin.codegen.parser.SpecLoader;
import io.github.describeadmin.codegen.parser.SpecLoaderBridge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SpecLoaderMutaGate1Test {

    @Test
    void parseLayoutPlaceholderMustYieldNonNullLayout() {
        List<String> errors = new ArrayList<>();
        // Provide an invalid layout value to trigger the placeholder branch
        SpecLoader.LayoutChoice choice = SpecLoaderBridge.resolveLayout(
                null,            // no CLI override
                "badValue",      // invalid layout from spec
                null,            // no env variable
                errors);

        // An error should have been recorded
        assertThat(errors).isNotEmpty();

        // The placeholder layout should not be null (mutation would cause null here)
        assertThat(choice.layout()).isNotNull();

        // The origin should refer to the spec key
        assertThat(choice.origin()).contains("spec 的 layout 键");
    }
}
