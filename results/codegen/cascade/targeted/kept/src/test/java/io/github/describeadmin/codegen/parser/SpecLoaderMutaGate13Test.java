package io.github.describeadmin.codegen.parser;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;
import io.github.describeadmin.codegen.model.ModuleSpec;
import static org.junit.jupiter.api.Assertions.*;

class SpecLoaderMutaGate13Test {

    @Test
    void columnInSpecifiedSnakeCaseIsAccepted() {
        String yaml = """
                basePackage: com.example.demo
                module: foo
                entity: Foo
                table: biz_foo
                fields:
                  - name: fooName
                    type: string
                    column: foo_name
                    length: 100
                    nullable: false
                """;

        ModuleSpec spec = SpecLoader.parse(new Yaml().load(yaml), "test.yaml");

        assertEquals(1, spec.fields().size());
        assertEquals("foo_name", spec.fields().get(0).column());
    }
}
