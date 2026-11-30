package io.github.describeadmin.codegen.parser;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import io.github.describeadmin.codegen.parser.SpecLoader;
import io.github.describeadmin.codegen.parser.SpecException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SpecLoaderMutaGate9Test {

    @Test
    void missingModuleFieldIsRequired() {
        // Spec without the mandatory 'module' key
        String yaml = """
                basePackage: com.example.demo
                entity: Project
                table: biz_project
                comment: 项目
                fields:
                  - name: projectName
                    type: string
                    length: 50
                    nullable: false
                """;

        Object raw = new Yaml().load(yaml);

        assertThatThrownBy(() -> SpecLoader.parse(raw, "test.yaml"))
                .isInstanceOf(SpecException.class)
                .hasMessageContaining("缺少必填项 module");
    }
}
