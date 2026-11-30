package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

final class CodegenCliMutaGate45Test {

    @Test
    void unknownParameterShouldReturnOneAndNotZero() throws Exception {
        // Create a temporary spec file so that any later checks on existence would pass,
        // but the return value should come from the unknown argument case.
        Path specFile = Files.createTempFile("spec", ".yaml");
        try {
            // Prepare a print stream to capture output (not strictly needed).
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(baos, true, "UTF-8");

            int result = CodegenCli.run(new String[]{specFile.toString(), "--unknown"}, out);

            // Under current code the default branch returns 1.
            assertEquals(1, result, "Unknown argument should cause the CLI to exit with code 1");
        } finally {
            Files.deleteIfExists(specFile);
        }
    }
}
