package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CodegenCliMutaGate29Test {

    @TempDir
    Path tmp;

    private static List<Path> findExampleSpecs() throws Exception {
        List<Path> result = new ArrayList<>();
        Path dir = Path.of("").toAbsolutePath();
        for (int level = 0; level < 5 && dir != null; level++) {
            Path ex = dir.resolve("examples");
            if (Files.isDirectory(ex)) {
                try (Stream<Path> s = Files.walk(ex, 3)) {
                    s.filter(Files::isRegularFile)
                            .filter(p -> {
                                String n = p.getFileName().toString();
                                return n.endsWith(".yaml") || n.endsWith(".yml");
                            })
                            .sorted()
                            .forEach(result::add);
                }
            }
            dir = dir.getParent();
        }
        return result;
    }

    @Test
    void dryRunSummaryUsesWillWriteWording() throws Exception {
        List<Path> specs = findExampleSpecs();
        Throwable last = null;
        int attempt = 0;
        for (Path specFile : specs) {
            Path outDir = Files.createDirectory(tmp.resolve("out" + (attempt++)));

            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream ps = new PrintStream(buf, true, StandardCharsets.UTF_8);
            int code;
            try {
                code = CodegenCli.run(new String[]{
                        specFile.toString(), "--out", outDir.toString(), "--dry-run"}, ps);
            } catch (RuntimeException e) {
                last = e;
                continue;
            }
            String text = buf.toString(StandardCharsets.UTF_8);
            assertEquals(0, code, text);
            assertTrue(text.contains("完成：将写入 8 个文件，跳过 0 个"), text);
            assertTrue(!text.contains("完成：写入"), text);
            return;
        }
        fail("no example spec could be loaded (found " + specs.size() + "): " + last);
    }
}
