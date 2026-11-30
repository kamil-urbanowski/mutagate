package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.parser.SpecLoader;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CodegenCliMutaGate36Test {

    @TempDir
    Path tmp;

    private List<Path> candidates() throws Exception {
        List<Path> result = new ArrayList<>();
        Path dir = Path.of("").toAbsolutePath();
        for (int i = 0; i < 4 && dir != null; i++, dir = dir.getParent()) {
            Path examples = dir.resolve("examples");
            if (Files.isDirectory(examples)) {
                try (Stream<Path> s = Files.walk(examples, 3)) {
                    s.filter(Files::isRegularFile)
                            .filter(p -> {
                                String n = p.getFileName().toString();
                                return n.endsWith(".yaml") || n.endsWith(".yml");
                            })
                            .sorted()
                            .forEach(result::add);
                }
            }
        }
        String yaml = "basePackage: com.example.demo\n"
                + "module: user\n"
                + "entity: User\n"
                + "table: sys_user\n"
                + "comment: 用户\n"
                + "apiPrefix: /api/user\n"
                + "fields:\n"
                + "  - name: userName\n"
                + "    type: String\n"
                + "    comment: 用户名\n";
        Path guess = tmp.resolve("guess.yaml");
        Files.writeString(guess, yaml, StandardCharsets.UTF_8);
        result.add(guess);
        return result;
    }

    @Test
    void runPrintsModuleHeaderLine() throws Exception {
        StringBuilder failures = new StringBuilder();
        int idx = 0;
        for (Path spec : candidates()) {
            idx++;
            ModuleSpec s;
            try {
                s = SpecLoader.load(spec, null);
            } catch (Exception e) {
                failures.append(spec).append(": ").append(e).append('\n');
                continue;
            }
            Path outDir = tmp.resolve("out" + idx);
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream ps = new PrintStream(buf, true, StandardCharsets.UTF_8);
            int code = CodegenCli.run(new String[] {
                    spec.toString(), "--out", outDir.toString(), "--dry-run"}, ps);
            String output = buf.toString(StandardCharsets.UTF_8);
            assertEquals(0, code, output);
            String expected = "模块: " + s.comment() + " (" + s.module() + ")";
            assertTrue(output.contains(expected),
                    "header line missing, expected '" + expected + "', output was:\n" + output);
            return;
        }
        fail("No candidate spec could be loaded:\n" + failures);
    }
}
