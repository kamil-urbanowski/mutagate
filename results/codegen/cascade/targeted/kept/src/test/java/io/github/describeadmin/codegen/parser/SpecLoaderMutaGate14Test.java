package io.github.describeadmin.codegen.parser;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import static org.assertj.core.api.Assertions.assertThat;

final class SpecLoaderMutaGate14Test {

    @Test
    void fieldWithMissingCommentDefaultsToName() {
        String yaml = """
                basePackage: com.example.demo
                module: project
                entity: Project
                table: biz_project
                fields:
                  - name: foo
                    type: string
                """;

        ModuleSpec spec = SpecLoaderBridge.parse(new Yaml().load(yaml), "test.yaml");
        assertThat(spec.fields()).hasSize(1);

        FieldSpec field = spec.fields().get(0);
        assertThat(field.type()).isEqualTo(FieldType.STRING);
        // When comment is omitted, it should default to the field name
        assertThat(field.comment()).isEqualTo("foo");
        // Indexing should default to false
        assertThat(field.indexed()).isFalse();
        // Nullable should default to true
        assertThat(field.nullable()).isTrue();
    }
}
