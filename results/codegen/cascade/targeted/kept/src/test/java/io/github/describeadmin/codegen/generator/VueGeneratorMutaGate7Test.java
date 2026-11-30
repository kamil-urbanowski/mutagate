package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.parser.SpecLoader;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("验证规则包含必填校验")
class VueGeneratorMutaGate7Test {

    @Test
    @DisplayName("非空字段应生成 required: true 规则")
    void requiredRulesArePresent() throws Exception {
        ModuleSpec spec = SpecLoader.load(Path.of("examples/project.yaml"));
        String pageSource = VueGenerator.page(spec);

        // 统计生成的规则中 required: true 的出现次数
        Pattern pattern = Pattern.compile("required: true");
        Matcher m = pattern.matcher(pageSource);
        long count = m.results().count();

        assertThat(count)
                .as("页面代码中应至少包含一条 required: true 规则")
                .isGreaterThan(0);
    }
}
