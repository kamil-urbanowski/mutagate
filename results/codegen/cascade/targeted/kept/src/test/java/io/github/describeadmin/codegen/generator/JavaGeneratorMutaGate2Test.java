package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.parser.SpecLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JavaGenerator mutation guard")
class JavaGeneratorMutaGate2Test {

    @Test
    @DisplayName("controller without query fields does not import or add listMethod")
    void controllerWithoutQueryFieldsGuard() throws Exception {
        // load a spec that has query fields
        ModuleSpec spec = SpecLoader.load(Path.of("examples/project.yaml"));

        // create a copy with an empty field list → no query fields
        ModuleSpec emptySpec = new ModuleSpec(
                spec.basePackage(),
                spec.module(),
                spec.entity(),
                spec.table(),
                spec.comment(),
                spec.apiPrefix(),
                spec.layout(),
                spec.layoutOrigin(),
                List.of()
        );

        String src = JavaGenerator.controller(emptySpec);

        // Verify that imports for query wrapper types are not added
        assertThat(src).doesNotContain("com.baomidou.mybatisplus.core.conditions.Wrapper");
        assertThat(src).doesNotContain("com.baomidou.mybatisplus.core.conditions.query.QueryWrapper");
        assertThat(src).doesNotContain("java.util.Map");

        // Verify that the overridden buildListWrapper is not injected
        assertThat(src).doesNotContain("buildListWrapper");
    }
}
