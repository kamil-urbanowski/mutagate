package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.parser.SpecLoader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class VueGeneratorMutaGate2Test {

    private static ModuleSpec spec;

    @BeforeAll
    static void setUp() throws Exception {
        spec = SpecLoader.load(Path.of("examples/project.yaml"));
    }

    /** Test that the generated page contains the initial form model values. */
    @Test
    void formModelProducesInitialValues() {
        String page = VueGenerator.page(spec);
        for (FieldSpec f : spec.fields()) {
            String expected = buildInitialLine(f);
            assertThat(page).contains(expected);
        }
    }

    // Replicates the logic of VueGenerator.initialValue for the test.
    private static String buildInitialLine(FieldSpec f) {
        return "  " + f.name() + ": " + initialValue(f) + ",";
    }

    private static String initialValue(FieldSpec f) {
        return switch (f.type()) {
            case STRING, TEXT, DATE, DATETIME, LONG -> "''";
            case INT, DECIMAL -> "undefined as number | undefined";
            case FLAG -> "1";
        };
    }
}
