package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.parser.SpecLoader;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class VueGeneratorMutaGate3Test {

    @Test
    void formInitialValuesRetainQuotes() throws Exception {
        // Load the example spec used by the existing tests
        ModuleSpec spec = SpecLoader.load(Path.of("examples/project.yaml"));

        // Generate the Vue page for the module
        String page = VueGenerator.page(spec);

        // The generated form model must contain the JavaScript string literal
        // for text‑based fields (e.g. projectName). If initialValue returns
        // an empty string, the generated code would be e.g. "projectName: ,"
        // which does not contain the required "' '".
        assertThat(page).contains("projectName: ''");
    }
}
