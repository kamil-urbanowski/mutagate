package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

final class CodegenCliMutaGate22Test {

    @Test
    void testRunWithMissingSpec() throws IOException {
        // Arrange – a non‑existent spec file
        Path tempDir = Files.createTempDirectory("codegen-test");
        Path missingSpec = tempDir.resolve("missing-spec.yaml");
        String[] args = {missingSpec.toAbsolutePath().toString()};

        // Capture output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outContent, true, StandardCharsets.UTF_8);

        // Act – run the CLI
        int result = CodegenCli.run(args, out);

        // Assert – the CLI should exit with code 1 and report the missing file
        assertEquals(1, result);
        String output = outContent.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("✗ Spec 文件不存在"));
    }
}
