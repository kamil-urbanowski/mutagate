package io.github.describeadmin.codegen.parser;

import io.github.describeadmin.codegen.parser.SpecLoader;
import io.github.describeadmin.codegen.parser.SpecException;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SpecLoaderMutaGate10Test {

    @Test
    void missingEntityResultInSpecException() {
        // YAML missing the required “entity” key
        String yaml = """
                basePackage: com.example.demo
                module: project
                table: biz_project
                fields:
                  - name: projectName
                    type: string
                    length: 128
                """;

        // In the current implementation a missing entity triggers a SpecException via
        // the require() helper. If the line that calls require() is removed,
        // parsing would succeed and this test would fail.
        SpecException e = assertThrows(SpecException.class, () ->
                SpecLoader.parse(new Yaml().load(yaml), "test.yaml"));

        // Ensure the failure is due to the missing required field.
        assertTrue(e.errors().stream()
                .anyMatch(msg -> msg.contains("缺少必填项 entity")),
                () -> "Expected an error about missing entity, got: " + e.errors());
    }
}
