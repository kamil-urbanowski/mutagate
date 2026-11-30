package io.github.describeadmin.codegen.parser;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SpecLoaderMutaGate11Test {

    @Test
    void missingTableMustTriggerRequireError() {
        final String yaml = """
                basePackage: com.example.demo
                module: project
                entity: Project
                fields:
                  - name: projectName
                    type: string
                    length: 128
                    nullable: false
                    comment: 项目名称
                    query: like
                    indexed: true
                """;

        Object raw = new Yaml().load(yaml);

        assertThatThrownBy(() -> SpecLoader.parse(raw, "test.yaml"))
                .isInstanceOf(SpecException.class)
                .hasMessageContaining("缺少必填项 table");
    }
}
