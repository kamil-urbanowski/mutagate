package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

final class CodegenCliMutaGate35Test {

    @Test
    void missingSpecFileCausesErrorPrintAndExitCode1() throws Exception {
        // Arrange: a path that does not exist
        Path tempDir = Files.createTempDirectory("codegen_test");
        String nonexistentSpec = tempDir.resolve("spec.yaml").toString();
        Files.deleteIfExists(tempDir.resolve("spec.yaml")); // ensure non‑existent

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outContent, true, StandardCharsets.UTF_8);

        // Act
        int exitCode = CodegenCli.run(new String[] { nonexistentSpec }, ps);

        // Assert
        String output = outContent.toString(StandardCharsets.UTF_8);
        assertEquals(1, exitCode, "Exit code should be 1 when spec file is missing");
        assertTrue(
                output.contains("✗ Spec 文件不存在:"),
                "Output should contain the spec‑missing error message");
    }
}
