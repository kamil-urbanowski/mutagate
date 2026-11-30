package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.generator.JavaGenerator;
import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.parser.SpecLoader;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JavaGeneratorMutaGate1Test {

    @Test
    void controllerQueryDocIsRenderedCorrectly() throws Exception {
        ModuleSpec spec = SpecLoader.load(Path.of("examples/project.yaml"));
        String src = JavaGenerator.controller(spec);

        // The Javadoc should contain the query document header
        assertThat(src).contains("\n * <p>列表查询支持的条件：");

        // Verify each query field appears in the Javadoc list
        List<FieldSpec> queryFields = spec.queryFields();
        for (FieldSpec f : queryFields) {
            String listItem = "<li>{@code " + f.name() + "} —— " + f.comment()
                    + "（" + f.query().name().toLowerCase() + "）";
            assertThat(src).contains(listItem);
        }

        // The list should be closed properly
        assertThat(src).contains("\n * </ul>");
    }
}
