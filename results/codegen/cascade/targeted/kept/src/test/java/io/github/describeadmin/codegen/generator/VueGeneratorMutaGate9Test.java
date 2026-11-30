package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.parser.SpecLoader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("VueGenerator search model gate test")
class VueGeneratorMutaGate9Test {

    private static ModuleSpec spec;

    @BeforeAll
    static void init() throws Exception {
        spec = SpecLoader.load(Path.of("examples/project.yaml"));
    }

    @Test
    @DisplayName("搜索 model 包含 RANGE 字段的起止键")
    void searchModelContainsRangeKeys() {
        String page = VueGenerator.page(spec);

        // 对于 queryField startDate（类型 date，QueryMode.RANGE），生成的搜索项应为
        //   startDateEnd: undefined as string | undefined,
        //   startDateStart: undefined as string | undefined,
        assertThat(page).contains("  startDateEnd: undefined as string | undefined,")
                         .contains("  startDateStart: undefined as string | undefined,");
    }
}
