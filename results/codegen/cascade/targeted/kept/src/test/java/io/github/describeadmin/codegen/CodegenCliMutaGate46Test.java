package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

final class CodegenCliMutaGate46Test {

    @Test
    void runWithMissingSpec_returns1_andPrintsMessage() throws Exception {
        // Create a temporary file path that does not exist
        Path tempSpec = Files.createTempFile("spec", ".yaml");
        Files.delete(tempSpec); // ensure the file is missing

        String[] args = {tempSpec.toString()};

        // Capture output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outContent, true, "UTF-8");

        int returnCode = CodegenCli.run(args, out);

        String output = outContent.toString("UTF-8");

        // The program should exit with code 1 when spec is missing
        assertEquals(1, returnCode, "Expected return code 1 for missing spec file");

        // And the output should mention the missing spec file
        assertEquals(
                "✗ Spec 文件不存在: " + tempSpec.toAbsolutePath() + System.lineSeparator(),
                output);
    }
}
