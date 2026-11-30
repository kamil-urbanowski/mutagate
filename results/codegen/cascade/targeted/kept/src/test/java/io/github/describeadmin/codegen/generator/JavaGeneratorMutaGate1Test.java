package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.parser.SpecLoader;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JavaGenerator mutation guard")
class JavaGeneratorMutaGate1Test {

    @Test
    @DisplayName("Controller includes query docs when query fields exist")
    void controllerShouldContainQueryDocWhenQueryFieldsNonEmpty() throws Exception {
        // Load the same spec used in the original tests
        ModuleSpec spec = SpecLoader.load(Paths.get("examples/project.yaml"));

        // Generate the controller source
        String src = JavaGenerator.controller(spec);

        // The spec contains at least one query field (e.g. projectName),
        // so the generated source must include its list‑item Javadoc fragment.
        assertThat(src)
                .as("Generated controller should contain query documentation")
                .contains(" *   <li>{@code projectName}");
    }
}
