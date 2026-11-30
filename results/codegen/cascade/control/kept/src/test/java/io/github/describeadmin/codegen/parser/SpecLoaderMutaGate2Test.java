package io.github.describeadmin.codegen.parser;

import io.github.describeadmin.codegen.model.Layout;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

final class SpecLoaderMutaGate2Test {

    @Test
    void emptyCliOverrideResultsInErrorAndDefaultLayout() {
        // An empty CLI override still triggers layout parsing and error reporting.
        List<String> errors = new ArrayList<>();
        SpecLoader.LayoutChoice choice = SpecLoader.resolveLayout("", null, null, errors);

        // The layout should fall back to the default nested layout
        assertThat(choice.layout()).isEqualTo(Layout.NESTED);
        // The origin should reflect the CLI parameter
        assertThat(choice.origin()).isEqualTo("--layout 参数");

        // Because the value is empty, an error is recorded
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0))
                .contains("--layout 参数")
                .contains("只能是 nested 或 flat");
    }
}
