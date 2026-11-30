package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.parser.SpecLoader;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MenuSqlGenerator header validation")
class MenuSqlGeneratorMutaGate2Test {

    private static ModuleSpec spec;

    @BeforeAll
    static void load() throws Exception {
        spec = SpecLoader.load(Path.of("examples/project.yaml"));
    }

    @Test
    @DisplayName("Header comments must appear in generated SQL")
    void headerIsPresentInGenerate() {
        String sql = MenuSqlGenerator.generate(spec);
        assertThat(sql).contains("菜单与权限点")
                       .contains("-- 由 codegen 生成");
    }
}
