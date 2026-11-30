package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.*;
import java.util.Comparator;

public class CodegenCliMutaGate33Test {

    @Test
    public void testUnknownArgumentProducesErrorMessageAndUsage() throws Exception {
        Path tmpDir = Files.createTempDirectory("codegen-test");
        try {
            // Create an empty spec file so the existence check passes
            Path spec = Files.createFile(tmpDir.resolve("spec.yaml"));
            Files.writeString(spec, "");

            String[] args = new String[]{spec.toString(), "--invalid"};

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(bos, true, "UTF-8");

            int returnCode = CodegenCli.run(args, out);
            String output = bos.toString("UTF-8");

            assertEquals(1, returnCode, "run should return 1 for unknown argument");
            assertTrue(output.contains("✗ 未知参数:"), "Output should contain unknown‑argument error message");
        } finally {
            // clean up temporary files
            Files.walk(tmpDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (Exception ignored) {
                     }
                 });
        }
    }
}
