package io.github.describeadmin.codegen.parser;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to ensure that the boundary check for indexed VARCHAR length is **strict**
 * (i.e. ≤ MAX_INDEXED_VARCHAR is allowed). If the condition is changed to
 * <strong>greater‑than‑or‑equal</strong> (>=) the test will throw a
 * {@link io.github.describeadmin.codegen.parser.SpecException} and fail.
 */
class SpecLoaderMutaGate12Test {

    @Test
    void indexed191DoesNotError() {
        String yaml = """
                basePackage: com.example.demo
                module: test
                entity: Test
                table: biz_test
                fields:
                  - name: myField
                    type: string
                    length: 191
                    indexed: true
                """;

        // Parse the YAML string using SpecLoaderBridge
        Object raw = new Yaml().load(yaml);
        ModuleSpec spec = SpecLoaderBridge.parse(raw, "test.yaml");

        // Verify the parsed field respects the boundary (length 191 is allowed)
        FieldSpec f = spec.fields().get(0);
        assertThat(f.type()).isEqualTo(FieldType.STRING);
        assertThat(f.length()).isEqualTo(191);
    }
}
