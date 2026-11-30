package io.github.describeadmin.codegen.parser;

import io.github.describeadmin.codegen.parser.SpecException;
import io.github.describeadmin.codegen.parser.SpecLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Test that verifies the mandatory {@code basePackage} check. */
@DisplayName("SpecLoader mandatory field test")
class SpecLoaderMutaGate8Test {

    @Test
    @DisplayName("missing basePackage triggers SpecException")
    void missingBasePackageYieldsError() {
        String yaml = """
                module: project
                entity: Project
                table: biz_project
                fields:
                  - name: field1
                    type: string
                """;
        assertThatThrownBy(() -> SpecLoader.parse(new Yaml().load(yaml), "test.yaml"))
                .isInstanceOf(SpecException.class)
                .satisfies(e -> {
                    SpecException se = (SpecException) e;
                    // The error message produced by the call to `require(errors, basePackage, ...)`
                    se.errors().stream()
                            .filter(msg -> msg.contains("缺少必填项 basePackage"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("expected basePackage error not found"));
                });
    }
}
